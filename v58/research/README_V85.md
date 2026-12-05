# V85 evidence

Fresh local inventory: 36 research inputs, 14 ELF libraries, four DEX files. Five priority Unity bundles parsed. Selected records: GameObject (1) 4003; MonoScript (115) 402; Texture2D (28) 48; Sprite (213) 25. Total 4478. Records contain class_id, path_id and bytes. Path IDs are scoped to their serialized resource. No object field values or native behavior recovered.

Use `python v58/research/summarize_objects.py MGM_V85_objects.json` with the separately generated local evidence file. The raw archive and assets are not included. Android integration, full object decoding and regression tests remain pending.
