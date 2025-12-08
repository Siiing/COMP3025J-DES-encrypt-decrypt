# Encryption/Decryption Android App

An Android application for encrypting and decrypting text using DES and AES encryption algorithms, with performance testing capabilities.

## Features

- **Text Encryption**: Input plain text and encrypt it to ciphertext
- **Text Decryption**: Input ciphertext and decrypt it back to plain text
- **File Import & Encryption**: Import text files (.txt) and encrypt their content
- **File Decryption**: Import encrypted files and decrypt them with a key
- **Algorithm Performance Comparison**: Compare encryption/decryption performance between DES and AES algorithms

## Technical Details

- **Language**: Java
- **Platform**: Android
- **Encryption Algorithms**:
  - DES (Data Encryption Standard)
  - AES (Advanced Encryption Standard) - 128-bit
- **Cipher Mode**: ECB with PKCS5 padding

## Performance Testing Features

The app includes comprehensive performance testing capabilities:

### Test Parameters

- **Data Size Options**: 1KB, 10KB, 100KB, 500KB, 1MB, 5MB
- **Iteration Count**: Customizable number of test repetitions
- **Algorithm Selection**: Test DES, AES, or both
- **Operation Type**: Encryption, Decryption, or both

### Performance Metrics

- Total execution time (nanoseconds)
- Average time per iteration
- Processing speed (bytes per nanosecond)
- Results exportable to CSV format
