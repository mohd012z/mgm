"""Offline audit of manually reviewed recording samples. No game or live access."""
import argparse
import csv
import json
from collections import Counter
from pathlib import Path
from typing import Iterable

REQUIRED = ('sample_ms', 'display_status', 'detector_label', 'ground_truth', 'note')
STATUSES = {'REFERENCE_ONLY', 'UNCONFIRMED', 'READING_SHOWN', 'NO_READING'}


def audit(rows: Iterable[dict]) -> dict:
    counts = Counter()
    truths = Counter()
    outcomes = Counter()
    errors = Counter()
    seen = set()
    previous = -1
    for row in rows:
        if any(field not in row or not isinstance(row[field], str) for field in REQUIRED):
            raise ValueError('missing review fields')
        ts = int(row['sample_ms'])
        if ts < 0 or ts in seen or ts <= previous:
            raise ValueError('timestamps must be unique and increasing')
        previous = ts
        seen.add(ts)
        status = row['display_status'].strip()
        if status not in STATUSES:
            raise ValueError('invalid display status')
        counts[status] += 1
        label, truth = row['detector_label'].strip(), row['ground_truth'].strip()
        # A visible status alone is not a verified output or ground truth.
        if truth:
            truths['annotated'] += 1
            if not label:
                outcomes['unknown'] += 1
            elif label == truth:
                outcomes['correct'] += 1
            else:
                outcomes['incorrect'] += 1
                errors[(truth, label)] += 1
        else:
            truths['unannotated'] += 1
    evaluated = outcomes['correct'] + outcomes['incorrect']
    annotated = truths['annotated']
    total = len(seen)
    return {'samples': total,
            'display_status_counts': {k: counts[k] for k in sorted(STATUSES)},
            'explicit_unconfirmed_fraction': counts['UNCONFIRMED']/total if total else None,
            'ground_truth_samples': annotated,
            'unannotated_samples': truths['unannotated'],
            'correct_observations': outcomes['correct'],
            'incorrect_observations': outcomes['incorrect'],
            'unknown_observations_with_truth': outcomes['unknown'],
            'coverage_on_annotated': evaluated/annotated if annotated else None,
            'accuracy_when_observed': outcomes['correct']/evaluated if evaluated else None,
            'correct_fraction_on_annotated': outcomes['correct']/annotated if annotated else None,
            'error_pairs': [{'expected': a, 'observed': b, 'count': n}
                            for (a,b),n in sorted(errors.items())]}


def read_rows(path: Path):
    with path.open(newline='', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        if reader.fieldnames is None or any(k not in reader.fieldnames for k in REQUIRED):
            raise ValueError('missing CSV headers')
        return list(reader)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('review_csv', type=Path)
    args = p.parse_args()
    print(json.dumps(audit(read_rows(args.review_csv)), indent=2, ensure_ascii=False))
