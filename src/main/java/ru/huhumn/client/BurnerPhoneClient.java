package ru.huhumn.client;

import net.minecraft.client.Minecraft;
import ru.huhumn.client.screen.ContractBoardScreen;

/** Client-only contract board opener used by the reusable burner-phone item. */
public final class BurnerPhoneClient {
    private BurnerPhoneClient() {
    }

    public static void openContractBoard() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return;
        if (!(minecraft.screen instanceof ContractBoardScreen)) {
            minecraft.setScreen(new ContractBoardScreen());
        }
    }
}
