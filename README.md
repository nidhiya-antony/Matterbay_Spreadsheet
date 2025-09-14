# Matterbay_Spreadsheet

## Problem
Implement a spreadsheet backend supporting two operations:
- `void setCellValue(String cellId, Object value)`
- `int getCellValue(String cellId)`

### Example
```java
setCellValue("A1", 13)
setCellValue("A2", 14)
getCellValue("A1") -> 13
setCellValue("A3", "=A1+A2")
getCellValue("A3") -> 27
setCellValue("A4", "=A1+A2+A3")
getCellValue("A4") -> 54
Edge Cases

Referencing an unset cell → exception

Circular reference between cells → exception

Invalid token in formula → exception

Empty formula (= only) → exception

Case-insensitive cell IDs (a1 = A1)# Matterbay_Spreadsheet

## Problem
Implement a spreadsheet backend supporting two operations:
- `void setCellValue(String cellId, Object value)`
- `int getCellValue(String cellId)`

### Example
```java
setCellValue("A1", 13)
setCellValue("A2", 14)
getCellValue("A1") -> 13
setCellValue("A3", "=A1+A2")
getCellValue("A3") -> 27
setCellValue("A4", "=A1+A2+A3")
getCellValue("A4") -> 54


Edge Cases

Referencing an unset cell → exception

Circular reference between cells → exception

Invalid token in formula → exception

Empty formula (= only) → exception

Case-insensitive cell IDs (a1 = A1)

SAMPLE OUTPUT

A1 = 13
A2 = 14
A3 = 27
A4 = 54
After changing A1=20, A3 = 34
After changing A1=20, A4 = 68

Testing unset reference:
Error (expected): Referenced cell B2 is not set

Testing circular reference:
Error (expected circular): Circular reference detected at C1


