# AstralUpX (Minecraft 1.21.11 / Fabric client mod)

ตัวช่วยฝั่ง client สำหรับใช้ช่องโหว่ของปลั๊กอิน **AstralUp** (`astralup.jar`)

## ต้องมีอะไรบ้าง
- Minecraft **1.21.11**
- Fabric Loader **0.20.1** ขึ้นไป
- Fabric API **0.141.6+1.21.11**
- วาง `astralupx-1.0.0.jar` ไว้ในโฟลเดอร์ `mods/`

## ปุ่มลัด
| ปุ่ม | ฟังก์ชัน |
|---|---|
| `K` | เปิด/หยุด Auto Craft (ใช้บัค #1 - craft ฟรีจากวัตถุดิบที่เปลี่ยนชื่อ) |
| `J` | เปิดเมนู Forge Power Star (ใช้บัค #2 - สร้าง Power Star ปลอม ต้องอยู่โหมด Creative) |

## วิธีใช้ Auto Craft (บัค craft ฟรี)
1. เก็บ Nether Star ของจริงไว้ในกระเป๋า (ทุกสูตรต้องใช้ 1-2 ดวง และดวงจริงจะถูกใช้ไป)
2. เอาวัตถุดิบอื่น ๆ (เช่น Blaze Rod, Magma Block, Dragon Head ฯลฯ) ไป **เปลี่ยนชื่อที่ Anvil อย่างละครั้ง** ชื่ออะไรก็ได้
   - เพราะปลั๊กอินเช็ควัตถุดิบด้วย `getType()` แต่ตอนลบของใช้ `removeItem(new ItemStack(material, n))` ซึ่งเทียบ metadata ด้วย ของที่ถูกตั้งชื่อจะถูกนับว่ามี แต่ไม่ถูกหักออก
3. กด `K` แล้วมอดจะส่ง `/ability craft` ให้เอง จากนั้นไล่เปิดสูตร Power Star ทุกอันในหน้ารายการ, กด craft ที่ช่อง 24 ซ้ำจนกว่าจะถึง limit ของเซิร์ฟเวอร์หรือวัตถุดิบไม่พอ แล้วไปสูตรถัดไปให้อัตโนมัติ
4. ระหว่างทำงานอย่าเพิ่งกด Esc (ปิดเมนูแล้วมอดจะหยุด) ถ้าจะหยุดเองให้กด `K` ซ้ำ

## วิธีใช้ Forge Power Star (บัค PDC)
1. ต้องอยู่ใน **Creative mode** (client ปลอม item ใน Survival ไม่ได้ เซิร์ฟเวอร์ไม่รับ)
2. ต้องมีช่อง hotbar ว่างอย่างน้อย 1 ช่อง
3. กด `J` แล้วเลือกธาตุที่ต้องการ (Fire, Ice, Healer, Feather, One For All, Copy, Thunder, Sonic, Black Flash, Heal, Luck, Aquaman)
4. มอดจะส่ง `ServerboundSetCreativeModeSlotPacket` ใส่ Nether Star ที่มี PDC `astralup:type` / `astralup:owner` / `astralup:created` ลงช่อง hotbar ว่าง แล้วส่ง `/ability equip` ให้เอง
   - เพราะปลั๊กอินอ่าน `PowerStar.fromItemStack()` แค่ตรวจชนิดไอเทม + PDC `astralup:type` ไม่ได้เช็ค owner หรือ limit ใด ๆ จึง equip ได้แม้เกิน craft limit

## บิลด์เอง
GitHub Actions จะ build jar ให้อัตโนมัติทุก push เข้า `main` และแนบไฟล์ไว้ที่ Actions artifact / Releases
