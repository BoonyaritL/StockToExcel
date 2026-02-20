# รายงานโปรเจค: Stock-To-Excel (Functional Programming on Network)

## � บทนำ: โปรเจคนี้คืออะไร?
โปรเจค **Stock-To-Excel** คือแอปพลิเคชันสำหรับดึงข้อมูลราคาหุ้นย้อนหลังจากตลาดหุ้นทั่วโลก (ผ่าน Yahoo Finance) มาวิเคราะห์และแสดงผลในรูปแบบกราฟ พร้อมทั้งมีความสามารถในการส่งออกข้อมูล (Export) ออกมาเป็นไฟล์ Excel (.xlsx) เพื่อนำไปใช้งานต่อในด้านการเงินหรือสถิติ

### 🎯 เป้าหมายหลัก (Objectives)
1.  **การเชื่อมต่อเครือข่าย (Network)**: ดึงข้อมูลแบบ Real-time/Historical จากภายนอกผ่าน HTTP Request
2.  **การประมวลผลข้อมูล (Processing)**: นำข้อมูล JSON ที่มีความซับซ้อนมาวิเคราะห์ กรอง และจัดรูปแบบใหม่
3.  **การแสดงผล (Presentation)**: แสดงกราฟเส้น (Time Series Chart) และ UI ที่ใช้งานง่าย
4.  **การประยุกต์ใช้ FP**: ท้าทายการเขียนโปรแกรมแบบเดิมด้วยการใช้ Functional Programming ในทุกส่วนของระบบ

---

## 🔍 ฟีเจอร์และการทำงาน (What & How)
โปรเจคนี้มีการทำงานที่เป็นลำดับขั้นตอนดังนี้:

### 1. การค้นหาข้อมูล (Search & Fetch)
*   **ทำอะไร**: ผู้ใช้กรอกชื่อย่อหุ้น (Ticker Symbol) เช่น AAPL, TSLA, หรือ PTT.BK
*   **ทำยังไง**: โปรแกรมจะส่ง HTTP GET Request ไปยัง API ของ Yahoo Finance โดยระบุช่วงเวลา (Range) และความถี่ของข้อมูล (Interval) ที่ต้องการ เช่น ย้อนหลัง 1 ปี แบบรายวัน

### 2. การแปลงข้อมูล (Data Transformation)
*   **ทำอะไร**: แปลงข้อมูลดิบรูปแบบ JSON ที่รับมาจากเครือข่ายเป็นข้อมูลที่โปรแกรมเข้าใจ
*   **ทำยังไง**: ใช้แนวคิด **Functional Pipeline** ในการแกะโครงสร้าง JSON ที่ซับซ้อน กรองเอาค่าที่เป็น Null ออก และสร้างเป็นอ็อบเจกต์ Immutable (Record) เพื่อความปลอดภัยของข้อมูล

### 3. การแสดงผลกราฟ (Visualization)
*   **ทำอะไร**: นำราคาปิด (Adj. Close) มาวาดเป็นกราฟเส้น
*   **ทำยังไง**: ใช้ Library **JFreeChart** โดยประมวลผลข้อมูลเข้าสู่ Dataset ด้วย Java Streams เพื่อความรวดเร็วและโค้ดที่กระชับ

### 4. การส่งออกเป็น Excel (Exporting)
*   **ทำอะไร**: สร้างไฟล์ Excel พร้อมรูปแบบที่สวยงาม
*   **ทำยังไง**: ใช้ **Apache POI** ร่วมกับลอจิกแบบ Functional ในการวนลูปสร้างแถวและคอลัมน์แบบ Declarative ผู้ใช้สามารถเลือกได้ว่าจะส่งออกข้อมูลส่วนไหนบ้าง (Open, High, Low, Close) ผ่านหน้าจอ Settings

---

## 📂 วิเคราะห์ไฟล์สำคัญ (Key Files Analysis)
เพื่อให้เห็นภาพชัดเจนขึ้น นี่คือไฟล์หลักที่เป็นหัวใจของวิชา **Functional Programming on Network**:

### 1. `Parser.java` (The Data Ingestor)
*   **หน้าที่**: ติดต่อกับ Yahoo Finance API ผ่านเครือข่าย และแปลงข้อมูล JSON เป็น Java Objects
*   **ความสำคัญ**: เป็นจุดเริ่มต้นของ **Data Pipeline**. ไฟล์นี้ใช้ `in.lines()` เพื่อรับข้อมูลแบบ Stream และใช้ `IntStream` ร่วมกับ `record` เพื่อทำการ **Data Mapping** ข้อมูลจาก Network ให้เป็นแบบ Immutable ทำให้ข้อมูลมีความเสถียรและไม่มี Side-effects

### 2. `ExcelCreator.java` (The Transformer)
*   **หน้าที่**: นำข้อมูลหุ้นที่ผ่านการประมวลผลแล้วมาสร้างเป็นไฟล์ Excel
*   **ความสำคัญ**: แสดงถึงการใช้ **Functional Iteration**. แทนที่จะใช้ nested for-loop แบบเดิม เราใช้ `IntStream.range().filter()` เพื่อคัดเลือกและวางข้อมูลลงใน Cell ต่างๆ อย่างแม่นยำและอ่านง่ายขึ้น

### 3. `Data.java` (The Immutable State)
*   **หน้าที่**: เป็นที่เก็บข้อมูล (Data Container) สำหรับราคาหุ้นทั้งหมด
*   **ความสำคัญ**: ถูกออกแบบใหม่ให้ใช้ **Interface `List`** ทันที เพื่อรองรับการทำงานกับ Streams API ได้อย่างลื่นไหล และเป็นโครงสร้างข้อมูลแบบ Immutable ที่พร้อมส่งต่อ (Pass-around) ไปยังส่วนต่างๆ ของระบบโดยไม่ต้องกังวลเรื่องการถูกแก้ไขค่า

### 4. `GuiActions.java` (The Coordinator)
*   **หน้าที่**: เชื่อมโยงการทำงานระหว่าง GUI และ Core Logic (Network/Excel)
*   **ความสำคัญ**: ใช้ **Functional Orchestration**. ไฟล์นี้ใช้ `Optional.ifPresentOrElse()` เพื่อตัดสินใจว่าจะแสดงผลข้อมูล (Success) หรือแสดงข้อความผิดพลาด (Failure) ที่เกิดจากการดึงข้อมูลผ่านเครือข่าย ช่วยให้ Flow ของโปรแกรมชัดเจนกว่าการใช้ if-else แบบเดิม

### 5. `FXFileChooserHelper.java` (Side-effect Handler)
*   **หน้าที่**: จัดการหน้าต่างบันทึกไฟล์ (Save Dialog)
*   **ความสำคัญ**: จัดการกับ **UI Side-effects** ในรูปแบบ Functional โดยใช้ `Consumer<File>` เพื่อรับ Call-back เมธอดเมื่อผู้ใช้เลือกไฟล์เสร็จสิ้น ทำให้การทำงานข้ามเธรดระหว่าง JavaFX และ Swing เป็นไปอย่างปลอดภัยและเป็นระเบียบ

---

ในวิชา **Functional Programming on Network** โปรเจคนี้แสดงให้เห็นถึงการจัดการข้อมูลที่รับมาจากเครือข่าย (Data from Network) อย่างมีประสิทธิภาพดังนี้:

### 1. **Network Data Stream Processing**
ข้อมูลจาก Yahoo Finance API ที่ไหลผ่านเครือข่ายมาในรูปแบบ JSON ไม่ได้ถูกประมวลผลด้วยการเขียนขั้นตอนลอจิกซับซ้อน แต่ถูกมองเป็น **Data Stream** ที่สามารถนำมาผ่านกระบวนการ Pipeline ได้:
*   **Pipeline Pattern**: ข้อมูลดิบจากเครือข่าย -> `in.lines()` (Stream of Strings) -> `Collectors.joining()` -> JSON Object -> `IntStream` (Data Mapping) -> `Collectors.toList()`
*   **ประโยชน์**: ช่วยให้การไหลของข้อมูลจากเครือข่ายไปยังส่วนแสดงผล (GUI) มีความต่อเนื่องและตรวจสอบความถูกต้องได้ง่ายในทุกขั้นตอนของ Pipeline

### 2. **Declarative Network Handling**
แทนที่จะใช้ `while(readLine())` ซึ่งเป็นวิธีการแบบทีละขั้นตอน (Step-by-step) เราเปลี่ยนมาใช้การระบุ "สิ่งที่ต้องการจาก Network" เช่น:
*   การใช้ `in.lines()` เพื่อเปลี่ยน BufferedReader (Input จากเครือข่าย) ให้เป็น Stream ทันที ทำให้เราสามารถใช้พลังของ Functional API ในการจัดการข้อมูลที่รับมาได้โดยไม่ต้องการตัวแปรชั่วคราว (Mutable state)

### 3. **Handling Network Uncertainties with Functional Patterns**
การสื่อสารผ่านเครือข่ายมีความไม่แน่นอนสูง (เช่น API ล่ม, ข้อมูลไม่ครบ, ชื่อหุ้นผิด) เราจึงนำหลักการ FP มาช่วยจัดการ:
*   **Optional for Network Response**: ในคลาส `Parser` และ `GuiActions` เราใช้ `Optional.ofNullable()` ในการห่อหุ้มข้อมูลที่ได้มาจากเครือข่าย เพื่อป้องกันความผิดพลาดหาก API ส่งค่าว่างกลับมา หรือเกิดข้อผิดพลาดในการเชื่อมต่อ
*   **Declarative Error Handling**: การใช้ `ifPresentOrElse` ช่วยให้เราแยก logic ระหว่าง "กรณีที่เครือข่ายทำงานปกติ" กับ "กรณีที่เกิดข้อผิดพลาด" ออกจากกันอย่างชัดเจน (Separation of Concerns)

### 4. **Transformation & Immutability of Network Data**
ข้อมูลหุ้น (Quotes) ที่ได้รับจากเครือข่ายจะถูกแปลงสภาพ (Transform) จาก JSON Array ไปเป็น **Immutable Records** ทันที เพื่อให้มั่นใจได้ว่าข้อมูลที่เราดึงมาจาก API จะไม่ถูกดัดแปลง (No Side-effects) ในขณะที่โปรแกรมกำลังทำงานหรือส่งต่อข้อมูลไปยังส่วนการสร้าง Excel

---

## 🏗 โครงสร้างลอจิกการสื่อสารเครือข่าย (Refactored)

| ส่วนของ Network | เทคนิค Functional ที่นำมาใช้ |
| :--- | :--- |
| **Data Ingestion** | ใช้ `in.lines()` เพื่อรับข้อมูลแบบ Stream-based จากเครือข่าย |
| **Data Mapping** | ใช้ `mapToObj` เพื่อเปลี่ยน JSON ดิบเป็น Java Objects (DTO) |
| **Data Filtering** | ใช้ `filter` เพื่อกรองข้อมูลที่ผิดพลาดหรือค่า Null จากเครือข่าย |
| **State Management** | ใช้ `Optional` และ `Record` เพื่อรักษาความถูกต้องของสถานะข้อมูล |

---



## 💡 สรุปสิ่งที่ได้เรียนรู้จากโปรเจคนี้
1. **โค้ดสะอาดขึ้น (Cleaner Code)**: ลด Boilerplate code และการประกาศตัวแปรชั่วคราว (Helper variables)
2. **แก้ไขง่าย (Maintainability)**: การแยก Logic ออกเป็น Function สั้นๆ ทำให้การทดสอบและการแก้ไขทำได้เฉพาะจุด
3. **การประยุกต์ใช้ใน Network Java**: เรียนรู้การเขียนโปรแกรมเครือข่าย (HTTP Request) โดยใช้หลักการ Functional เพื่อจัดการกับ Data Streams ที่ไหลมาจาก API อย่างมีประสิทธิภาพ


