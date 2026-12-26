# Java File Handling Demo

A Java exercise that registers people (key, first name, last name, age) through a Swing form and reads and writes the records to a binary file. The source code and identifiers are in Spanish.

## Features

- Form and record table in one window, with a minimalist custom design (no external libraries).
- Add, edit and delete records. Each change is saved to the file right away, through a temporary file so a failed write never corrupts the data.
- Validation: unique positive key, letters-only names, age between 0 and 130, numeric fields that accept digits only.
- Search by key, first name or last name, ignoring accents and case. Columns can be sorted.
- Open or create another data file. The last file used is remembered.
- Export to CSV (`;` separator, UTF-8 with BOM, opens correctly in Excel).
- Keyboard shortcuts: Enter saves, Esc clears, Delete removes the selected row, Ctrl+F searches, Ctrl+O opens a file.

## Data file

The binary format is the same as in the original version (`int` key, `UTF` first name, `UTF` last name, `int` age per record). On first run the program opens `C:\Temporal\archivo7.txt` if it exists; otherwise it uses `%USERPROFILE%\RegistroDatos\registros.dat`.

## Structure

- `AA_ArchivosManejo/src/gui`: window, theme and custom Swing components.
- `AA_ArchivosManejo/src/logica`: record model, validation and record management.
- `AA_ArchivosManejo/src/persistencia`: binary file read/write and CSV export.

## Run

Mark `AA_ArchivosManejo/src` as the source root and launch `gui.Main` (Java 11 or later). The sources are UTF-8.

From the command line:

```
javac -encoding UTF-8 -d out AA_ArchivosManejo/src/*/*.java
java -cp out gui.Main
```
