# C-KZG-4844 Java Integration Demo

This project demonstrates how to use the [C-KZG-4844](https://github.com/ethereum/c-kzg-4844) library via its Java bindings (EIP-4844) using real data from Ethereum mainnet. This is for the orginal version of EIP-4844, where proofs are over blobs, not cells. Therefore, when picking a blob to verify (e.g. from [Etherscan](https://etherscan.io/blob/0x010b91fe89d5ad9c77c75375848808cdfac9ef8b6363c1010ee975def4ee76db?bid=7121933) or [blobscan](https://blobscan.com/blob/0x01c009877d97fa9e98760ded180e1cca0555e241d4581efb9235bea1b76aace3)). Pick something that is consistent with the original EIP-4844 (Dencun) spec and not the latest Fusaka version.

**Security:** In any production environment the trusted setup file "trusted_setup.txt" must be retrieved directly from the c-kzg repository.

## Prerequisites

- **Java JDK 17**
- **Unix-like OS** (macOS, Linux) for standard compilation.
- **Maven** (`mvn`) or **cURL** to fetch the Java Native Interface dependencies.

## Setup

The backend integration points are built via Gradle Wrapper (`gradlew`).

1. Download the repository (or run directly in this template directory).
2. The `trusted_setup.txt` should be available in `src/main/resources/trusted_setup.txt`. If missing, download it via:

```bash
curl -sL https://raw.githubusercontent.com/ethereum/c-kzg-4844/main/src/trusted_setup.txt -o src/main/resources/trusted_setup.txt
```

## Running the Application

To download dependencies, compile and run the Java test suite against the local data:

```bash
# Run via Gradle application plugin
./gradlew run
# test
./gradlew test
```

## Supported EIP-4844 KZG Functions

This application exercises the following EIP-4844 cryptographic properties from the `ethereum.ckzg4844` class:

- `blobToKzgCommitment(byte[] blob)`
- `computeBlobKzgProof(byte[] blob, byte[] commitmentBytes)`
- `verifyBlobKzgProof(byte[] blob, byte[] commitmentBytes, byte[] proofBytes)`
- `verifyBlobKzgProofBatch(byte[] blobs, byte[] commitmentsBytes, byte[] proofsBytes, long count)`
- `computeKzgProof(byte[] blob, byte[] zBytes)`
- `verifyKzgProof(byte[] commitmentBytes, byte[] zBytes, byte[] yBytes, byte[] proofBytes)`

It also demonstrates the basic initializations: `loadNativeLibrary()`, `loadTrustedSetup()`, and `freeTrustedSetup()`.

## Testing Your Own Blob Data

To verify data of your own choosing, you can pull blobs from Ethereum blob explorers like [Blobscan.com](https://blobscan.com).

Find a transaction or block on Blobscan and select a specific **Blob**.
Copy the blob data, along with its associated commitment and proof. These can be used to construct JSON objects. Examples of such objects are in `src/main/resources/`

Alternatively, some users may choose to use Google API to download the RAW blob: In the Blobscan interface: 
    - Look for the **"Data Storage References"** section.
    - Click the link next to **"Google Cloud Storage"**. This will open the raw binary file in your browser or trigger a download.
    for example: `https://storage.googleapis.com/blobscan-production/1/01/f4/0c/01f40ce02bee3568fdc6c807646854a850b7152a8c9287c0c5aa4304788b35d3.bin`

    - Copy the link and download it via terminal:
      ```bash
      curl -L <GCS_LINK> -o src/main/resources/blob.bin
      ```
A previous version of this repo used the binary files instead of JSON.

## Obtaining blobs using the Fetch Utility

To easily download new blob data from Blobscan, use the provided Python utility script:

```bash
# Usage: python3 utilities/fetch_blob.py <versioned_hash>
python3 utilities/fetch_blob.py 0x01f40ce02bee3568fdc6c807646854a850b7152a8c9287c0c5aa4304788b35d3
```

This will create a JSON file named `<vhash>.json` in the current directory with the following standardized format:
- `vhash`: Versioned hash (with `0x` prefix)
- `blob`: 128KB hex string (with `0x` prefix)
- `commitment`: KZG commitment (with `0x` prefix)
- `proof`: KZG proof (with `0x` prefix)

## JSON Data Format
All cryptographic fields in JSON files (`vhash`, `blob`, `commitment`, `proof`) are standardized as hexadecimal strings starting with the `0x` prefix.

