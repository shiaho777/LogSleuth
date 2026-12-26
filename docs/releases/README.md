# Release notes · 发布说明

Write the release body in `docs/releases/vX.Y.Z.md` before pushing the matching tag. The workflow uses that file on GitHub. See [0.6.1](./v0.6.1.md) and the [release runbook](../developer/release.md).

1. Run `python3 scripts/draft_release_notes.py --list` to list merged pull requests. Review the complete commit range as well.
2. After the version bump, run `python3 scripts/draft_release_notes.py` to print a draft. Save your edited text in a new file for the upcoming version.
3. Start each language with a short summary. Group the changes under **Added**, **Improved** and **Fixed**, omitting empty sections. Explain what the reader can do now. Link each entry to its pull request or direct commit.
4. Put English first, then the literal marker `<!-- zh-CN -->` on its own line, then the Chinese text. Check that versions, features and links match.

## 中文写法

推送标签前，先在 `docs/releases/vX.Y.Z.md` 写好对应版本的发布说明。GitHub Release 会直接使用该文件。参考 [0.6.1](./v0.6.1.md#更新内容) 和[发布流程](../zh/developer/release.md)。

1. 运行 `python3 scripts/draft_release_notes.py --list` 查看已合并的 PR，同时核对上个版本以来的所有提交。
2. 修改版本号后，运行 `python3 scripts/draft_release_notes.py` 查看草稿。为即将发布的版本新建文件，写入整理后的说明。
3. 两种语言分别用一句话概括变化。按 **新增、改进、修复** 分组，没有内容的分组可以省略。每条说明用户现在能做什么，附上对应 PR 或直接提交的链接。
4. 英文在上，中文在下。中间单独一行写 `<!-- zh-CN -->`。逐项核对版本号、功能和链接。
