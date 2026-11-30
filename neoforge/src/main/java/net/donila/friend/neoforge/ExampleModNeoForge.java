package net.donila.friend.neoforge;

import net.neoforged.fml.common.Mod;

import net.donila.friend.ExampleMod;

@Mod(ExampleMod.MOD_ID)
public final class ExampleModNeoForge {
    public ExampleModNeoForge() {
        // Run our common setup.
        ExampleMod.init();
    }
}
