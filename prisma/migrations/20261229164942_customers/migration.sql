-- CreateTable
CREATE TABLE "Customer" (
    "id" TEXT NOT NULL PRIMARY KEY,
    "name" TEXT NOT NULL,
    "brand" TEXT,
    "mobile" TEXT,
    "phone" TEXT,
    "address" TEXT,
    "notes" TEXT,
    "isSample" BOOLEAN NOT NULL DEFAULT false,
    "createdAt" DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updatedAt" DATETIME NOT NULL
);

-- RedefineTables
PRAGMA defer_foreign_keys=ON;
PRAGMA foreign_keys=OFF;
CREATE TABLE "new_CuttingTemplate" (
    "id" TEXT NOT NULL PRIMARY KEY,
    "code" TEXT NOT NULL,
    "name" TEXT NOT NULL,
    "customerName" TEXT,
    "customerId" TEXT,
    "boxType" TEXT NOT NULL,
    "status" TEXT NOT NULL DEFAULT 'active',
    "lengthMm" REAL,
    "widthMm" REAL,
    "heightMm" REAL,
    "sheetWidthMm" REAL,
    "sheetHeightMm" REAL,
    "perSheet" INTEGER,
    "material" TEXT,
    "thicknessMm" REAL,
    "printCoating" TEXT,
    "storageLocation" TEXT,
    "madeAt" DATETIME,
    "maker" TEXT,
    "madeCost" INTEGER,
    "usageCount" INTEGER NOT NULL DEFAULT 0,
    "lastUsedAt" DATETIME,
    "notes" TEXT,
    "tags" TEXT,
    "isSample" BOOLEAN NOT NULL DEFAULT false,
    "createdAt" DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updatedAt" DATETIME NOT NULL,
    CONSTRAINT "CuttingTemplate_customerId_fkey" FOREIGN KEY ("customerId") REFERENCES "Customer" ("id") ON DELETE SET NULL ON UPDATE CASCADE
);
INSERT INTO "new_CuttingTemplate" ("boxType", "code", "createdAt", "customerName", "heightMm", "id", "isSample", "lastUsedAt", "lengthMm", "madeAt", "madeCost", "maker", "material", "name", "notes", "perSheet", "printCoating", "sheetHeightMm", "sheetWidthMm", "status", "storageLocation", "tags", "thicknessMm", "updatedAt", "usageCount", "widthMm") SELECT "boxType", "code", "createdAt", "customerName", "heightMm", "id", "isSample", "lastUsedAt", "lengthMm", "madeAt", "madeCost", "maker", "material", "name", "notes", "perSheet", "printCoating", "sheetHeightMm", "sheetWidthMm", "status", "storageLocation", "tags", "thicknessMm", "updatedAt", "usageCount", "widthMm" FROM "CuttingTemplate";
DROP TABLE "CuttingTemplate";
ALTER TABLE "new_CuttingTemplate" RENAME TO "CuttingTemplate";
CREATE UNIQUE INDEX "CuttingTemplate_code_key" ON "CuttingTemplate"("code");
PRAGMA foreign_keys=ON;
PRAGMA defer_foreign_keys=OFF;
