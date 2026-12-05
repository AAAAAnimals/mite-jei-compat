# MITE Mod Registry Compatibility 1.1.0

日期：2026-12-05。作者：**Animal**。运行环境：Minecraft 26.3 客户端。

针对 MITE 移除的原版内容，修复 JEI 远端燃料查询，并跳过 Jade 忽略列表中已知被移除且实际不存在的可选目标。JEI 与 Jade 为可选适配对象，不恢复被移除的游戏内容。

## 本次发布说明

- 源码公开，作者、网站、源码与问题反馈链接写入 JAR 元数据。
- 采用 Animal 自定义非商业分发许可。**禁止出售、兜售，禁止搭配本 Mod 制作收费整合包、付费下载及其他收费捆绑。** 不是标准 MIT 许可；第三方许可保持独立。
- 相对当前输入 JAR，仅更新 `fabric.mod.json` 的作者、许可、联系方式，新增 LICENSE 与第三方说明；所有原有类、游戏资源、依赖声明及 Mixin 注册保持原字节。
- 原源码 Java 25 编译通过，与现用包类集合及代码指令/签名核对一致；本模块现有离线测试通过 2 项。本轮未启动游戏，不代表实机验证。

## SHA-256

`[模组兼容修复]mite-jei-compat-1.1.0.jar`：`F3FBCC90C08C03409B5D145D8FF69662133B229B2679E9C511AF37919B4A64DC`。

源码 ZIP 校验值见 Release 附件 SHA256SUMS.txt。

许可：[LICENSE](https://github.com/AAAAAnimals/mite-jei-compat/blob/v1.1.0/LICENSE)。来源与第三方声明：[THIRD_PARTY_NOTICES.md](https://github.com/AAAAAnimals/mite-jei-compat/blob/v1.1.0/THIRD_PARTY_NOTICES.md)。
