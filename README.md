# Smart File Organizer (Intermediate Java Project)

A command-line Java application that sorts files in a chosen folder into category folders based on their file extensions.

## Features
- Preview the proposed file categories before changing anything.
- Move files into Documents, Images, Videos, Audio, Archives, Code, and Others folders.
- Copy files instead of moving them, preserving originals.
- Avoid overwriting existing files by creating numbered filenames.
- Validate folder paths and handle file-access errors.
- Display a summary of successful and failed file operations.

## Java concepts demonstrated
- Classes, objects, and encapsulation
- Enums and switch expressions
- ArrayList and Java collections
- Methods and modular program design
- Loops and conditional statements
- Exception handling
- Java NIO file and directory operations (`Path`, `Files`, `DirectoryStream`)
- Sorting with comparators and lambda expressions

## Requirements
- JDK 17 or newer
- VS Code with the Java Extension Pack, or another Java IDE

## Run in VS Code (Windows)
1. Extract this ZIP.
2. Open the `java_smart_file_organizer` folder in VS Code.
3. Open **Terminal > New Terminal**.
4. Check Java is installed:
   ```powershell
   java -version
   javac -version
   ```
5. Compile:
   ```powershell
   javac SmartFileOrganizer.java
   ```
6. Run:
   ```powershell
   java SmartFileOrganizer
   ```
7. When prompted, enter the full path of a test folder, for example:
   `C:\Users\YourName\Downloads\FileOrganizerTest`

## Safe testing
Create a separate test folder and place a few copied sample files in it. First choose option `1` to preview. Try option `3` to copy files into category folders while keeping originals. Only try option `2` after confirming you understand that it moves files from the selected folder.

The application processes files directly inside the selected folder; it does not recursively process files in subfolders. It creates an `Organized` folder inside the selected directory and skips directories.

## Project scope
This is a local educational utility. It does not upload, delete, or transmit files. Review the selected folder carefully before choosing the move option.
