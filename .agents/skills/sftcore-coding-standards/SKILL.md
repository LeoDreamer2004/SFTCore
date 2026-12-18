---
name: sftcore-coding-standards
description: SFTCore 项目的编码规范；在编写、修改、重构或审查本项目代码时使用。
---

# 项目编码规范
1. 所有代码、日志等一律使用英文，中文翻译应当仅出现在翻译键-值对JSON中
2. 不要在游戏内出现大段或零碎冗余文本。尽量用几个字写清楚，只有tooltip可以适当写。
3. 我们这个项目的任何更改请不要古板遵守最小修改原则，这种规则容易为了实现功能到处添加小代码，必须要确保代码的可读性和可维护性。对于复杂的逻辑，应当进行重构和优化，而不是仅仅修复bug。 
4. 尤其容易出现的但凡出现了下层功能向上层功能的泄露，此时立刻重组模块和功能，确保模块的独立性和功能的封装性。同级目录下的模块功能应当功能地位平等，不可在上层目录出现下层模块的功能实现。涉及到删改的，注意删除清理空文件夹。
5. 尽量减少硬编码字符串，尤其涉及到模组名，请使用 `IntegratedMods` 类中的常量。
6. 除特殊情况，不要修改 README.md。
7. 所有的变量名，除了 `String` 和基本数据类型，其余能用 `var` 则用 `var`。例如
  ```java
  String str = "hello";
  var arrayList = new ArrayList<String>();
  var object = Gson.fromJson(json, Object.class);
  ```
8. 尽量避免手写 NBT, 可以的话可以考虑用 CODEC 等等官方提供的接口。所有涉及到游戏内翻译，一律使用 `@DataGenScanned` 和 `@RegisterLanguage` 这两个我做的接口。
9. 遵照Alibaba规范，例如：if等必须用大括号包裹，`str.equals("hard")` 这种写法必须改为 `"hard".equals(str)`。
10. 原则上，涉及到 GTM 的核心逻辑（如机器、物品等，包含mixin之类）和 Ponder 的代码应使用 `javax.annotation.ParametersAreNonnullByDefault` 和 `net.minecraft.MethodsReturnNonnullByDefault` 的注解，其余的也可以选用。但是起罗列作用，或结构简单的不必加。
11. 若用户有 IntelliJ IDEA 的 MCP, 请使用其检查代码警告，同时尽量避免不必要的警告，若有一些不太适合或没什么必要解决的警告，尤其是 Mixin 机制导致的合理警告，向用户汇报。
12. 每次完成一个更改，应当向用户汇报修改的代码细节和实现方式。