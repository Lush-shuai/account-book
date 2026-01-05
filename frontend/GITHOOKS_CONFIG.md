# Git Hooks 配置

## 1. 安装 Husky

```bash
npm install husky lint-staged -D
npx husky install
npm pkg set scripts.prepare="husky install"
```

## 2. 配置 pre-commit hook

```bash
npx husky add .husky/pre-commit "npx lint-staged"
```

## 3. 配置 lint-staged

在 `package.json` 中添加：

```json
{
  "lint-staged": {
    "*.{js,jsx,ts,tsx,vue}": [
      "eslint --fix",
      "prettier --write"
    ],
    "*.{json,md}": [
      "prettier --write"
    ]
  }
}
```

## 4. Hook 说明

- **pre-commit**: 在提交前运行 ESLint 和 Prettier 检查
- **commit-msg**: 检查提交信息格式（可选）

## 5. 手动创建 hook

如果无法使用 Husky，可以手动创建 `.git/hooks/pre-commit`：

```bash
#!/bin/sh
. "$(dirname "$0")/_/husky.sh"

npm run lint
```

注意：此方式需要手动管理，不推荐。
