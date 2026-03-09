#!/usr/bin/env python3
import sys
import json
import urllib.request
import urllib.error
import os

def fetch_blob(vhash):
    api_url = f"https://api.blobscan.com/blobs/{vhash}"
    print(f"Fetching blob details from: {api_url}")
    
    try:
        with urllib.request.urlopen(api_url) as response:
            data = json.loads(response.read().decode())
    except urllib.error.URLError as e:
        print(f"Error fetching blob details: {e}")
        sys.exit(1)
    
    commitment = data.get("commitment")
    proof = data.get("proof")
    
    # Take the first storage reference
    storage_refs = data.get("dataStorageReferences", [])
    if not storage_refs:
        print("No data storage references found.")
        sys.exit(1)
    
    blob_url = storage_refs[0].get("url")
    print(f"Fetching raw blob data from: {blob_url}")
    
    try:
        with urllib.request.urlopen(blob_url) as response:
            blob_binary = response.read()
    except urllib.error.URLError as e:
        print(f"Error fetching raw blob data: {e}")
        sys.exit(1)
    
    blob_hex = blob_binary.hex()
    
    def to_0x_hex(s):
        if not s: return s
        if isinstance(s, bytes):
            s = s.hex()
        if not s.startswith("0x"):
            return "0x" + s
        return s

    output_data = {
        "vhash": to_0x_hex(vhash),
        "blob": to_0x_hex(blob_hex),
        "commitment": to_0x_hex(commitment),
        "proof": to_0x_hex(proof)
    }
    
    output_filename = f"{vhash}.json"
    with open(output_filename, 'w') as f:
        json.dump(output_data, f, indent=2)
    
    print(f"Successfully saved blob data to {output_filename}")

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python3 fetch_blob.py <versioned_hash>")
        sys.exit(1)
    
    vhash_input = sys.argv[1]
    fetch_blob(vhash_input)
