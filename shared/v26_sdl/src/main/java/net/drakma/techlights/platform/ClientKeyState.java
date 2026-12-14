package net.drakma.techlights.platform;

import com.mojang.blaze3d.platform.InputConstants;

final class ClientKeyState {
    private ClientKeyState() {
    }

    static boolean isDown(int key) {
        return InputConstants.isKeyDown(key);
    }
}
