# AstralUpX (Minecraft 1.21.11 / Fabric client mod)

ตัวช่วยฝั่ง client สำหรับใช้ช่องโหว่ของปลั๊กอิน **AstralUp** (`astralup.jar`) — รวมทุกบัคที่ผู้เล่นธรรมดา (ไม่ต้อง op) ใช้ได้ไว้ในเมนูเดียว

## ต้องมีอะไรบ้าง
- Minecraft **1.21.11**
- Fabric Loader **0.20.1** ขึ้นไป
- Fabric API **0.141.6+1.21.11**
- วาง `astralupx-1.2.0.jar` ไว้ในโฟลเดอร์ `mods/`

## ปุ่มลัด
| ปุ่ม | ฟังก์ชัน |
|---|---|
| `J` | เปิดเมนู **AstralUpX Exploit Menu** |
| `K` | เปิด/หยุด Auto Craft |

## เมนู (ปุ่ม J)
| ปุ่ม | บัคที่ใช้ | ต้องมีอะไร |
|---|---|---|
| **Auto Craft: ON/OFF** | คราฟต์ฟรีด้วยของเปลี่ยนชื่อที่ Anvil | วัตถุดิบเปลี่ยนชื่อ + Nether Star จริง |
| **Forge Power Star (Creative)** | ปลอม Power Star ด้วย PDC (creative only) | อยู่โหมด Creative |
| **Crash 2x2 Craft Grid** | APPLE×3 + GOLD_INGOT ในตาราง 2×2 → เซิร์ฟเด้ง `ArrayIndexOutOfBoundsException` | APPLE×3, GOLD_INGOT×1, กระเป๋าว่าง |
| **Clear 2x2 Grid** | ดึงของออกจากตารางคราฟต์ 2×2 | — |
| **Hopper Steal: Nearest Power Star** | วาง Hopper ที่ดาวที่เพิ่งดร็อป → ข้าม pickup protection 30 วิ | Hopper ใน hotbar, ดาวอยู่ในระยะ 4.5 บล็อก |
| **Auto Attack: ON/OFF** | ตีเป้าใกล้สุดทุก 14 tick เพื่อฟาร์ม Black Flash charge | มี BLACKFLASH, เป้าอยู่ในระยะ 3 บล็อก |
| **Break Weakest Tool** | สลับไปอุปกรณ์ความทนทานน้อยสุดใน hotbar แล้วตีหนึ่งครั้ง → ทุบแตก = ดาเมจ charge×2 | BLACKFLASH + อุปกรณ์ใกล้แตก |
| **Open /ability Menu** | เปิดเมนู /ability (ต้องมี permission `astralup.use` ตาม plugin.yml) | — |
| **Open /ability Craft** | เปิดเมนูคราฟต์ของปลั๊กอิน (ใช้กับ Auto Craft) | — |
| **Reroll Ability** | `/ability reroll` — ล้าง slot 1–3 ทั้งหมด (เสีย passive + ดาวดวงที่ 2) แล้วสุ่มดาวใหม่; permission `astralup.reroll` ไม่ถูกเช็คที่ไหนเลย | — |
| **Swap Equipped Slots 1 <-> 2** | `/ability swap` | — |
| **Unequip Slot 3 (passive)** | `/ability unequip 3` | — |
| **Skill 1-5** | ยิง `/ability use N` (ดาเมจข้าม PvP-off / claim, ทำลายบล็อก, แช่แข็ง, พิษ ฯลฯ) | มี Power Star ติดตั้ง |

## รายละเอียดบัค
1. **Auto Craft (คราฟต์ฟรี)** — ปลั๊กอินนับวัตถุดิบด้วย `getType()` แต่ลบด้วย `removeItem(new ItemStack(material, n))` ซึ่งเทียบ metadata → ของที่เปลี่ยนชื่อไม่ถูกหัก
   - วิธีใช้: เปลี่ยนชื่อวัตถุดิบที่ Anvil (ทั้ง stack ทีเดียว) → กด Auto Craft → มอดส่ง `/ability craft` แล้วไล่กดสูตรทุกอันจนถึง server limit
   - **astral_apple** (APPLE×6, GOLD_INGOT×2, GHAST_TEAR×1) ไม่มี Nether Star และไม่ limit → Golden Apple ฟรีไม่จำกัด
   - บัคนี้ใช้ได้เฉพาะเมนู `/ability craft` (โต๊ะคราฟต์ปกติไม่ติด)
   - อย่าเปลี่ยนชื่อ Nether Star (ดวงจริงถูกหักตามปกติ)
2. **Crash 2x2** — `ItemRecipe.matchesAt` ใช้ index แบบ 3×3 กับ array ยาว 4 ของตาราง 2×2 → exception ทุกครั้งที่ event ทำงาน (console spam/หน่วงเซิร์ฟ)
3. **Hopper Steal** — `PlayerPickupItemListener` ดักแค่ `PlayerPickupItemEvent`; Hopper เก็บผ่าน `InventoryPickupItemEvent` → วาง Hopper ใต้ดาวที่ดร็อปจากผู้เล่นตายแล้วเปิด chest เอาได้ทันที
4. **Permission** — `plugin.yml` บังคับ `astralup.use` กับทั้ง `/ability` และ `/bounty` จริง; ส่วน `astralup.reroll` **ไม่ถูกเช็คในโค้ดเลย** (ยกเลิก permission ก็ไม่ช่วย) และ `reroll()` เรียก `store.clear(uuid)` ล้างทั้ง 3 slot
5. **Black Flash** — ตีสะสม charge ไม่มี cap; `PlayerItemBreakEvent` (อาวุธแตก) ยิง `damage(charge×2)` ใส่เป้าแรกในระยะ 4×2×4 โดยไม่ต้องสุ่ม 10%; charge/cooldown ไม่ถูกล้างตอน logout → สะสมข้าม login ได้
6. **Claim/PvP bypass** — `DamageSystem.deal` และ `AuraField` ไม่เช็ค PvP/region; OFA สกิล 1 ทุบ 3×3 บล็อก (obsidian แตก); FIRE fireball `TerrainBlast.breakSphere` 60 บล็อก; HEALER สกิล 4 วางกระจก 5×3 — ใช้ `block.setType` ไม่ยิง event จึงข้าม claim/WorldGuard
7. **Freeze / พิษ / ลากทะลุกำแพง** — ICE สกิล 4 แช่แข็ง 5 วิ + `onFrozenMove` teleport กลับจุดเดิม; OFA สกิล 3 พิษทุก entity ในพื้นที่ (ไม่เช็ค PvP); OFA สกิล 2 ลากเป้าผ่านกำแพงได้
8. **Power Star ไม่ตรวจ owner** — `fromItemStack` อ่าน PDC ตรงๆ; ดาว owner ว่าง/ของคนอื่น/ดาวปลอม PDC ใช้ได้ทุกคน
9. **test-harness** — ถ้า `debug.test-harness: true` ผู้เล่นชื่อ `tester1`/`tester2` ได้ FEATHER, `tester3`/`ZenLunar` ได้ FIRE ทุกครั้งที่ join

## บิลด์เอง
GitHub Actions จะ build jar ให้อัตโนมัติทุก push เข้า `main` และแนบไฟล์ไว้ที่ Actions artifact / Releases
