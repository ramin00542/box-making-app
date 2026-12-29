-- CreateTable
CREATE TABLE "CuttingTemplate" (
    "id" TEXT NOT NULL PRIMARY KEY,
    "code" TEXT NOT NULL,
    "name" TEXT NOT NULL,
    "customerName" TEXT,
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
    "updatedAt" DATETIME NOT NULL
);

-- CreateTable
CREATE TABLE "TemplateFile" (
    "id" TEXT NOT NULL PRIMARY KEY,
    "templateId" TEXT NOT NULL,
    "kind" TEXT NOT NULL,
    "originalName" TEXT NOT NULL,
    "storedName" TEXT NOT NULL,
    "mimeType" TEXT NOT NULL,
    "sizeBytes" INTEGER NOT NULL,
    "createdAt" DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "TemplateFile_templateId_fkey" FOREIGN KEY ("templateId") REFERENCES "CuttingTemplate" ("id") ON DELETE CASCADE ON UPDATE CASCADE
);

-- CreateIndex
CREATE UNIQUE INDEX "CuttingTemplate_code_key" ON "CuttingTemplate"("code");

-- CreateIndex
CREATE UNIQUE INDEX "TemplateFile_storedName_key" ON "TemplateFile"("storedName");
