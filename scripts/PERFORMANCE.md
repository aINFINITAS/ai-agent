# Performance Optimization Guide for Ingestion

## Problem: Slow indexing with 11,657 chunks

The original implementation was slow because:
1. **Sequential processing**: One chunk at a time
2. **Heavy model**: ~500MB model (multilingual-e5-base)
3. **No batching**: Each embedding generated separately

## Solutions Applied

### 1. ✅ Batch Processing (15-20x faster)
```python
# Before: Process 1 chunk at a time
for chunk in chunks:
    embedding = model.encode([chunk])  # Very slow!

# After: Process 128 chunks at once
batch_texts = [chunk1, chunk2, ..., chunk128]
embeddings = model.encode(batch_texts)  # Much faster!
```

### 2. ✅ Lighter Model (4x faster, 4x smaller)
```python
# Before: 500MB model
model = "intfloat/multilingual-e5-base"

# After: 120MB model
model = "sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2"
```

### 3. ✅ GPU Support (if available)
```python
device = 'cuda' if torch.cuda.is_available() else 'cpu'
model = SentenceTransformer(model_name, device=device)
```

### 4. ✅ Embedding Normalization
```python
embeddings = model.encode(
    texts,
    normalize_embeddings=True  # Better similarity search
)
```

## Performance Estimates

For **11,657 chunks**:

| Configuration | Time Estimate | RAM Usage |
|--------------|---------------|-----------|
| **Original (E5-base, no batch)** | ~97 minutes | ~2GB |
| **Standard (MiniLM, batch=128)** | ~12 minutes | ~1.5GB |
| **Fast mode (--fast)** | ~2 minutes | ~500MB |
| **GPU (if available)** | ~3-5 minutes | ~2GB VRAM |

## Usage Options

### Standard (Recommended)
```bash
python scripts/ingest.py
```
- Model: paraphrase-multilingual-MiniLM-L12-v2 (120MB)
- Batch size: 128
- Time: ~12 minutes for 11,657 chunks
- Best balance of speed and quality

### Ultra-Fast Mode
```bash
python scripts/ingest.py --fast
```
- Model: gte-multilingual-base-v2.1-m2v (10MB!)
- 500x faster inference
- Time: ~2 minutes for 11,657 chunks
- Slightly lower quality but still good

### Vietnamese-Only Mode
```bash
python scripts/ingest.py --vietnamese-only
```
- Model: dangvantuan/vietnamese-embedding (135MB)
- Best quality for Vietnamese text
- Time: ~10 minutes for 11,657 chunks

### Custom Batch Size
```bash
# Larger batches = faster (needs more RAM)
python scripts/ingest.py --batch-size 256

# Smaller batches = slower (less RAM)
python scripts/ingest.py --batch-size 64
```

### Smaller Chunks (Faster indexing)
```bash
# Reduce chunk size = fewer chunks = faster
python scripts/ingest.py --chunk-size 500
```

## Memory Usage

| Batch Size | RAM Usage | Speed | Recommendation |
|-----------|-----------|-------|----------------|
| 64 | ~800MB | Normal | Low RAM systems |
| 128 | ~1.5GB | Fast | **Default** |
| 256 | ~3GB | Fastest | High RAM systems |
| 512 | ~6GB | Fastest | GPU/Server only |

## Optimization Tips

### 1. Use GPU if available
```python
# Check if GPU is available
import torch
print(torch.cuda.is_available())
```

### 2. Increase batch size (if you have RAM)
```bash
python scripts/ingest.py --batch-size 256
```

### 3. Use faster model for development
```bash
python scripts/ingest.py --fast
```

### 4. Reduce chunk size (less chunks to process)
Current: 11,657 chunks from 29 files = ~402 chunks/file

This seems very high! Check if:
- Files are very long
- Overlap is too large
- Chunk size is too small

Try:
```bash
python scripts/ingest.py --chunk-size 1200  # Larger chunks = fewer total
```

## Real-Time Progress

The script now shows:
```
Generating embeddings in batches...
Total chunks to process: 11,657
  Progress: 512/11,657 chunks (4.4%)
  Progress: 1,024/11,657 chunks (8.8%)
  Progress: 1,536/11,657 chunks (13.2%)
  ...
```

## Expected Timeline (11,657 chunks)

### CPU (Standard mode)
```
Load model: ~8s
Read files: ~2s
Generate embeddings: ~720s (12 minutes)
Create table: ~5s
───────────────────────────────
Total: ~12.5 minutes
```

### CPU (Fast mode)
```
Load model: ~2s
Read files: ~2s
Generate embeddings: ~110s (2 minutes)
Create table: ~5s
───────────────────────────────
Total: ~2 minutes
```

### GPU (Standard mode)
```
Load model: ~5s
Read files: ~2s
Generate embeddings: ~180s (3 minutes)
Create table: ~5s
───────────────────────────────
Total: ~3.5 minutes
```

## Troubleshooting

### Still too slow?
1. Try `--fast` mode
2. Increase `--batch-size` (if you have RAM)
3. Reduce `--chunk-size` to create fewer chunks
4. Check if GPU is being used

### Out of memory?
1. Reduce `--batch-size 64`
2. Use `--fast` mode (smaller model)
3. Close other applications

### Quality concerns?
1. Don't use `--fast` mode
2. Use standard or `--vietnamese-only` mode
3. Keep batch-size at 128 (doesn't affect quality)

## Model Comparison

| Model | Size | Speed | Vietnamese | Quality |
|-------|------|-------|-----------|---------|
| E5-base (old) | 500MB | 1x | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| MiniLM (default) | 120MB | 4x | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| GTE-m2v (--fast) | 10MB | 500x | ⭐⭐⭐ | ⭐⭐⭐ |
| Vietnamese (--vietnamese-only) | 135MB | 3x | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
