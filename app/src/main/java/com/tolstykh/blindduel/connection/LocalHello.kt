package com.tolstykh.blindduel.connection

import com.tolstykh.blindduel.game.GameSession

/** The introduction both sides send once connected, built in one place so host and joiner can't
 * drift on what it carries. The host ignores a joiner's maxHealth (see CreateViewModel). */
fun GameSession.localHello(): GameMessage.Hello =
    GameMessage.Hello(name = localPlayerName, maxHealth = matchMaxHealth, avatarId = localAvatar.id)
