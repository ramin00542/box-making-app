#!/usr/bin/env bash
# بررسی خودکار راز: کلید خام و الگوی توکن نباید در فایل‌های مخزن یا
# تاریخچه گیت باشد. تنها فایل مجاز، نسخه رمز‌شده کلید امضاست.
set -u
fail=0

# ۱) فایل کلید خام در فهرست فایل‌های ردیابی‌شده
raw=$(git ls-files | grep -Ei '\.(p12|pem|jks|keystore|key)$' || true)
if [ -n "$raw" ]; then
  echo "::error::فایل کلید خام در مخزن هست:"
  echo "$raw"
  fail=1
fi

# ۲) فایل کلید خام در تاریخچه
hist=$(git log --all --pretty=format: --name-only --diff-filter=A | sort -u | grep -Ei '\.(p12|pem|jks|keystore|key)$' || true)
if [ -n "$hist" ]; then
  echo "::error::فایل کلید خام در تاریخچه گیت هست:"
  echo "$hist"
  fail=1
fi

# ۳) الگوی توکن و کلید خصوصی در محتوای فایل‌ها (به‌جز همین اسکریپت و گزارش باگ‌ها)
pattern='ghp_[A-Za-z0-9]{20,}|github_pat_[A-Za-z0-9_]{20,}|AKIA[0-9A-Z]{16}|BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY|xox[baprs]-[A-Za-z0-9-]{10,}'
hits=$(git grep -nIE "$pattern" -- . ':(exclude).github/scripts/check-secrets.sh' ':(exclude)docs/BUGS.md' || true)
if [ -n "$hits" ]; then
  echo "::error::الگوی راز در فایل‌های مخزن پیدا شد:"
  echo "$hits"
  fail=1
fi

# ۴) الگوی کلید خصوصی در تاریخچه
if git log --all -p -S 'PRIVATE KEY' -- . ':(exclude).github/scripts/check-secrets.sh' ':(exclude)docs/BUGS.md' | grep -q 'BEGIN.*PRIVATE KEY'; then
  echo "::error::کلید خصوصی در تاریخچه گیت پیدا شد."
  fail=1
fi

if [ "$fail" -ne 0 ]; then
  exit 1
fi
echo "بررسی راز پاک است: کلید خام یا توکنی در مخزن و تاریخچه نیست."
