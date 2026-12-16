import unittest
from recording_review import audit, read_rows
from pathlib import Path


def row(ms, status='READING_SHOWN', label='', truth=''):
    return dict(sample_ms=str(ms),display_status=status,detector_label=label,ground_truth=truth,note='')


class ReviewTests(unittest.TestCase):
    def test_unconfirmed_sample_counts_not_accuracy(self):
        r=audit([row(0,status='REFERENCE_ONLY'),row(1,status='UNCONFIRMED'),row(2,status='UNCONFIRMED')])
        self.assertEqual(r['samples'],3)
        self.assertEqual(r['display_status_counts']['UNCONFIRMED'],2)
        self.assertEqual(r['ground_truth_samples'],0)
        self.assertIsNone(r['accuracy_when_observed'])
        self.assertIsNone(r['coverage_on_annotated'])

    def test_keeps_wrong_label_and_unknown(self):
        r=audit([row(0,label='circle',truth='triangle'),row(1,label='circle',truth='circle'),row(2,status='UNCONFIRMED',truth='circle')])
        self.assertEqual(r['incorrect_observations'],1)
        self.assertEqual(r['unknown_observations_with_truth'],1)
        self.assertEqual(r['correct_observations'],1)
        self.assertEqual(r['accuracy_when_observed'],.5)
        self.assertEqual(r['coverage_on_annotated'],2/3)
        self.assertEqual(r['correct_fraction_on_annotated'],1/3)
        self.assertEqual(r['error_pairs'],[{'expected':'triangle','observed':'circle','count':1}])

    def test_unlabeled_cannot_count_as_correct(self):
        r=audit([row(0,label='circle')]); self.assertIsNone(r['accuracy_when_observed']); self.assertEqual(r['unannotated_samples'],1)

    def test_duplicate_or_out_of_order_rejected(self):
        for rows in ([row(1),row(1)],[row(2),row(1)],[row(-1)]):
            with self.assertRaises(ValueError): audit(rows)

    def test_invalid_schema_and_state(self):
        with self.assertRaises(ValueError): audit([row(0,status='BAD')])
        with self.assertRaises(ValueError): audit([{'sample_ms':'0'}])

    def test_missing_csv_value_is_rejected(self):
        r=row(0); r['ground_truth']=None
        with self.assertRaises(ValueError): audit([r])

    def test_empty_has_no_rate(self):
        r=audit([]); self.assertIsNone(r['explicit_unconfirmed_fraction']); self.assertIsNone(r['accuracy_when_observed'])

    def test_synthetic_csv(self):
        r=audit(read_rows(Path(__file__).with_name('synthetic_review.csv')))
        self.assertEqual(r['samples'],4)
        self.assertEqual(r['ground_truth_samples'],3)
        self.assertEqual(r['incorrect_observations'],1)
        self.assertEqual(r['unknown_observations_with_truth'],1)
        self.assertEqual(r['correct_observations'],1)


if __name__=='__main__': unittest.main()
