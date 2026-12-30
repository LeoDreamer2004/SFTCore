---
name: sftcore-recipes
description: 在 SFTCore 中新增、调整、删除或排查制作配方时使用，涵盖 GTM 机器配方、工作台合成、分级物品升级、合金冶炼、印刷贴片批量替代和 ME 存储组件升级。仅调整 JEI 外观时无需使用。
---

# SFTCore 配方制作

## 系列升级必须先对照前几级

**凡是已有等级序列的物品，新增或调整配方前，必须先查同系列前几级的实际配方，沿用其规律。**

1. 先比较各级产量，再按单件对照材料用途、零件形态和数量比例。检查机器、研究条件、电压与基础耗时怎样递进，不要只看上一级就把所有数字翻倍。
2. 区分上一级成品是生产耗材、研究样品，还是只沿用它的材料。只有原系列逐级消耗成品时才这样升级。允许追加新阶段的特色原料，但除非用户明确要求，不要删换原有核心部件或改变产量。
3. 核对新材料是否生成了所需零件、该阶段能否取得，以及替代和批量路线是否同步。不能照旧时说明原因。

## 找到注册源头

以下路径相对于 `src/main/java/org/leodreamer/sftcore/`。

从 `SFTGTAddon` 和 `common/data/SFTRecipes.java` 追到 `common/data/recipe/` 下对应的配方类。先查 GTM 是否已根据材料属性、前缀或配方构建回调生成同类配方，再决定是否手写。
  删除自有配方时直接移除注册。处理上游批量生成的重复配方时，优先在生成处精确拦截。检查其他机器是否复制了该配方，例如低温回收站会复制真空冷冻配方。只在 JEI 隐藏配方仍能让机器执行它。
  工作台有序配方用 `SFTVanillaRecipeHelper`。材料参数直接写 `.arg('P', plate, Copper)`，使用 `TagPrefixEntry` 和 `MaterialRegistryEntry` 重载。

## 合金只用合金冶炼炉制备

在 `common/data/SFTMaterials.java` 里用 `alloy(...)` 声明组分、比例、温度和电压，让 GTM 生成 `alloy_blast_smelter` 配方。保留普通和气体加速两种版本，以及能运行同一配方类型的机器。

## 印刷贴片替代高级贴片

在 `common/data/recipe/electronics/PrintedCircuitRecipes.java` 中逐条手写替代配方，沿用原配方的电路组装机或装配线。按解锁阶段和量产需求选取，保留原配方。用 `_psmd` 后缀命名，在 `GTMRecipeTitles` 中沿用原系列和等级。不要通过全局标签替换或遍历所有电路自动生成。

1. 对照 GTM 的 `CircuitRecipes`，以实际消耗 `ADVANCED_SMD_*` 的版本为基准。有些晶体和湿件配方没有 `_asmd` 后缀。排除普通贴片和 SoC 路线。
2. 每种印刷贴片用量为对应高级贴片的 **1/8**，同等产量下基础耗时再减 **50%**。取最小正整数倍率 `k`，使每种高级贴片的原用量 `n` 乘 `k` 后都能被 8 整除。可对各项的 `8 / gcd(8, n)` 取最小公倍数。
3. 每项贴片用 `n × k / 8`，其他消耗品、流体、焊料和产出乘 `k`，基础耗时用 `原 duration × k / 2`。保留 EU/t、超净间要求及 `harderCircuitRecipes` 对产量的影响。电路编号、模具等非消耗条件保持原样。
4. 电路组装机靠回调补焊料时，同步放大 `solderMultiplier`（默认 1），由 GTM 生成锡和焊锡合金两版。用 `assembleSft` 注册两版的 JEI 标题。
5. 装配线保留物品和流体的输入顺序，显式写出按批量换算的焊料，用 `lineSft` 注册 JEI 标题。对于沿用 GTM 默认研究站配方的电路，向 `PrintedCircuitRecipes.assemblyLine` 传入原研究样品和 CWU/t，复用研究 ID 和数据载体。核对同一份研究数据可解锁新旧两版，且没有重复注册研究站配方。
