package org.leodreamer.sftcore.common.block;

import com.gregtechceu.gtceu.api.block.ActiveBlock;

import lombok.Getter;

public final class BondingHeadBlock extends ActiveBlock {

    @Getter
    private final int tier;

    public BondingHeadBlock(Properties properties, int tier) {
        super(properties);
        this.tier = tier;
    }
}
