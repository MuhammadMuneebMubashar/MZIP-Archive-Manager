# MZIP Archive Manager

<p align="center">
  <strong>A Custom Java-Based Folder Compression & Extraction Application</strong>
  <br/>
  Implementing Lossless Compression with Huffman Coding
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Language-Java_25-orange?style=for-the-badge&logo=openjdk"/>
  <img src="https://img.shields.io/badge/Interface-Java_Swing-blue?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/Algorithm-Huffman_Coding-purple?style=for-the-badge"/>
</p>

<p align="center">
  <a href="https://github.com/MuhammadMuneebMubashar/MZIP-Archive-Manager/stargazers">
    <img src="https://img.shields.io/github/stars/MuhammadMuneebMubashar/MZIP-Archive-Manager?style=social"/>
  </a>
  <a href="https://github.com/MuhammadMuneebMubashar/MZIP-Archive-Manager/network/members">
    <img src="https://img.shields.io/github/forks/MuhammadMuneebMubashar/MZIP-Archive-Manager?style=social"/>
  </a>
</p>

---

## Overview

MZIP is a desktop-based archive management application developed in Java. It implements a custom lossless compression workflow using **Huffman Coding**, allowing users to compress complete directory structures into archives and extract them when needed.

Rather than depending entirely on existing compression utilities, MZIP implements the fundamental mechanisms behind compression, including frequency analysis, Huffman tree construction, binary encoding, bit-level I/O, and archive management.

The project combines algorithm implementation with practical file-system operations and a modular Java Swing interface.

## Features

| Feature | Description |
|---|---|
| Folder Compression | Compress complete directory structures into an archive. |
| Folder Extraction | Reconstruct files and directories from an archive. |
| Huffman Coding | Custom frequency analysis, tree construction, and code generation. |
| Binary Encoding | Encode file contents into compressed bit sequences. |
| Bit-Level I/O | Dedicated bit reader and writer components. |
| Directory Traversal | Scan and represent nested folder structures. |
| Archive Management | Maintain archive entries and associated metadata. |
| Desktop Interface | Interactive Java Swing application. |
| Modular Design | Separate packages for algorithms, file systems, services, and UI. |

## Architecture

MZIP uses a modular package-based architecture. Each package is responsible for a specific part of the application, keeping algorithmic operations separate from file-system handling and user-interface logic.

### Project Structure

```text
MZIP-Archive-Manager/
│
├── Documentations/
│
└── src/
    │
    ├── app/
    │
    ├── archieve/
    │
    ├── compression/
    │
    ├── decompression/
    │
    ├── filesystem/
    │
    ├── huffman/
    │
    ├── io/
    │
    ├── service/
    │
    └── ui/
        └── components/
```

### Package Responsibilities

| Package | Purpose |
|---|---|
| `app` | Application entry point and initialization. |
| `archieve` | Archive entry representation and metadata. |
| `compression` | Frequency analysis, file encoding, and archive compression. |
| `decompression` | Archive decoding and extraction. |
| `filesystem` | Folder scanning, directory-tree representation, and path management. |
| `huffman` | Huffman nodes, tree construction, and code generation. |
| `io` | Bit-level reading and writing. |
| `service` | Application-level archive services and operation results. |
| `ui` | Main window, compression and extraction panels, settings, and UI components. |

## How It Works

### Compression Process

The compression pipeline transforms original file data into a compact binary representation.

```text
       Input Directory
              │
              ▼
        Folder Scanner
              │
              ▼
          Folder Tree
              │
              ▼
       Frequency Analysis
              │
              ▼
       Huffman Tree Builder
              │
              ▼
      Huffman Code Generator
              │
              ▼
          File Encoder
              │
              ▼
        Bit-Level Writer
              │
              ▼
         MZIP Archive
```

### Decompression Process

The decompression pipeline reverses the encoding process and reconstructs the original directory structure.

```text
         MZIP Archive
              │
              ▼
       Archive Processing
              │
              ▼
        Entry Extraction
              │
              ▼
      Huffman Tree Recovery
              │
              ▼
          Bit Reader
              │
              ▼
        Data Decoding
              │
              ▼
      File Reconstruction
              │
              ▼
      Original Directory
```

## Technology Stack

<p>
  <img src="https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Swing-GUI-blue?style=flat-square"/>
  <img src="https://img.shields.io/badge/Git-Version_Control-F05032?style=flat-square&logo=git&logoColor=white"/>
  <img src="https://img.shields.io/badge/IntelliJ_IDEA-IDE-black?style=flat-square&logo=intellijidea"/>
</p>

- **Java 25:** Core application development.
- **Java Swing:** Desktop graphical interface.
- **Java I/O and NIO:** File handling and binary operations.
- **Huffman Coding:** Lossless compression algorithm.
- **Data Structures:** Trees, nodes, and hierarchical representations.
- **Git:** Version control and project development.

## Getting Started

### Requirements

- Java Development Kit (JDK) 25.
- IntelliJ IDEA or another Java IDE.

### Clone the Repository

```bash
git clone https://github.com/MuhammadMuneebMubashar/MZIP-Archive-Manager.git
```

### Run Locally

1. Open the project in IntelliJ IDEA.
2. Configure JDK 25 as the project SDK.
3. Mark `src` as the source directory if necessary.
4. Locate `src/app/main.java`.
5. Run the `main` class.

## Technical Concepts

MZIP demonstrates the practical application of several computer science fundamentals:

- **Greedy Algorithms:** Frequency-based Huffman tree construction.
- **Binary Trees:** Tree construction and traversal.
- **Priority-Based Processing:** Organizing nodes by frequency during Huffman construction.
- **File-System Operations:** Recursive directory scanning and path management.
- **Bit Manipulation:** Encoding and decoding individual bits.
- **Binary File Processing:** Reading and writing non-text data.
- **Object-Oriented Programming:** Modular design and separation of responsibilities.

## Roadmap

The following are potential improvements for future development:

- [ ] Automated unit and integration tests.
- [ ] Archive integrity verification.
- [ ] Improved malformed-archive handling.
- [ ] Compression performance benchmarking.
- [ ] Memory optimization for large files.
- [ ] Support for additional compression algorithms.
- [ ] Improved cross-platform application packaging.

## Contributing

Contributions, bug reports, and suggestions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Test your implementation.
5. Submit a pull request describing your changes.

For bugs and feature suggestions, use the GitHub Issues section.

## Author

**Muhammad Muneeb Mubashar**

Software Engineering Student | Java Developer | Aspiring AI Engineer

- GitHub: [@MuhammadMuneebMubashar](https://github.com/MuhammadMuneebMubashar)

---

<p align="center">
  <strong>MZIP Archive Manager</strong>
  <br/>
  Built with Java. Driven by Algorithms. Designed for Learning.
</p>