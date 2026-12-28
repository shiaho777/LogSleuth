# 发布版本

推送到 `main` 可以部署文档。发布 Android 安装包和 SDK 需要推送版本标签。双语发布说明可参考 [0.6.3](../../releases/v0.6.3.md#更新内容)。

## 发布流程

1. 对照上次发布以来的所有提交和已合并的 PR，补上直接提交到 `main` 的用户可见变化。

   ```bash
   git fetch origin --tags
   git log --oneline "$(git describe --tags --match 'v*' --abbrev=0 origin/main)..origin/main"
   python3 scripts/draft_release_notes.py --list
   ```

2. 更新 `app/build.gradle.kts` 中的 `versionCode` 和 `versionName`。核对两种语言的 SDK 依赖、Termux 包名和版本链接。运行 `python3 scripts/draft_release_notes.py` 查看草稿，为新版本创建 `docs/releases/vX.Y.Z.md` 并写入[双语发布说明](../../releases/README.md#中文写法)。
3. 审核并合入版本改动，确认要打标签的提交通过 CI。将下面的 `X.Y.Z` 换成实际版本号。

   ```bash
   git checkout main
   git pull --ff-only
   git tag -a vX.Y.Z -m "LogSleuth X.Y.Z"
   git push origin vX.Y.Z
   ```

4. 在 GitHub Actions 查看 **Release**。工作流会核对标签与 `versionName`、检查说明文件、运行双语字符串检查和单元测试、用暂存 SDK 构建示例、测试桥接包并验证 APK 签名证书。
5. 运行 `gh release view vX.Y.Z`，核对双语内容和四个附件。等 **Docs Deploy** 完成后，查看[公开 Maven 仓库](https://shiaho777.github.io/LogSleuth/maven/io/github/shiaho777/logsleuth/logsleuth-sdk/maven-metadata.xml)。

| 附件 | 用途 |
| --- | --- |
| `LogSleuth-X.Y.Z.APK` | 已签名的 Android 查看器 |
| `logsleuth-sdk-X.Y.Z-maven.zip` | 本地 Maven 仓库 |
| `logsleuth-mcp-X.Y.Z.tgz` | Termux stdio 桥接包 |
| `LogSleuth-X.Y.Z-SHA256SUMS.txt` | 前三个文件的校验值 |

## 发布签名

打标签前，配置 GitHub Actions 的 `release` 环境。将 `LOGSLEUTH_RELEASE_KEYSTORE_BASE64`、`LOGSLEUTH_RELEASE_STORE_PASSWORD`、`LOGSLEUTH_RELEASE_KEY_ALIAS`、`LOGSLEUTH_RELEASE_KEY_PASSWORD` 设为环境机密，将公开的签名证书 SHA-256 指纹设为环境变量 `LOGSLEUTH_RELEASE_CERT_SHA256`。

按已暴露的密钥处理历史上提交到 Git 的签名材料。记录各渠道的证书，换签前验证能否从上个版本覆盖升级。Android 9 及以上可使用 v3 签名轮换，Android 8.x 需要另行安排迁移和会话保留方案。Google Play 有独立的签名升级流程。

参考 [Android APK 签名工具](https://developer.android.com/tools/apksigner)和 [Play 签名指南](https://developer.android.com/studio/publish/app-signing)。

## Termux MCP 桥接包

发布工作流会测试桥接程序，并在空 npm 缓存下离线安装打包结果。本地验证运行 `scripts/package_mcp.sh /tmp/logsleuth-mcp-local.tgz`。

## SDK 验证构建

```bash
./gradlew :sdk:publishReleasePublicationToStagingRepository -Plogsleuth.sdkVersion=0.0.0-local
./gradlew :sample:assembleDebug -Plogsleuth.sdkVersion=0.0.0-local
```

安装示例应用，导出日志 ZIP，再从查看器导入并回放。Maven 归档包含对应版本的 AAR、POM、Gradle 元数据和源码。

## 版本号

为 Android 升级递增 `versionCode`。工作流读取它，但不会和上一版比较。应用内更新会去掉 `BuildConfig.VERSION_NAME` 的构建后缀，再与 GitHub 标签的三段数字比较。0.6.3 的标签是 `v0.6.3`，版本代码是 `21`。

## 发布检查

- [ ] 运行 `python3 scripts/check_string_parity.py` 和 `./gradlew test lint assembleDebug`。
- [ ] 人工核对双语说明。工作流只检查说明文件是否存在。
- [ ] 确认发布和文档工作流成功，四个附件齐全。
- [ ] 在上个版本中点 **设置 → 关于 → 检查更新**，核对版本并验证覆盖升级后仍能打开原有会话。
