# Project Status
<!-- status-format: 1 -->
Updated: 2026-12-24
Summary: 2026.12.9 (LED bar memory use on 26.x, recolor recipes on 1.19.2 to 1.20.1, Forge 26.2 server crash) is released on GitHub and CurseForge.
Spend: none

## Released
- [x] Colored lights, wireless switch, strips, beacons and guide book, 1.19.2 to 26.4 (2026.12.1) (w:5)

## Fixes
- [~] 2026.12.2: beacon, guide book and strip remote left click on 26.3 and 26.4; compiled, not tried in a client, released as 2026.12.2 (w:1)

## Fabric packaging
- [~] One release jar per loader and Minecraft version; loads to the title screen on every build but Forge and NeoForge 1.19 to 1.20, released as 2026.12.2 (w:3)

## Listing
- [x] CurseForge gallery: 11 Diorama pictures uploaded and seen on the Media tab (w:2)

## Loading time
- [~] 2026.12.3: LED Light Bar loads fast on every version (multipart on 26.x, a mixin on 1.19.2 to 1.21.1); all 21 jars built; client load checked on Fabric 1.19.2 and 1.21.1 and NeoForge 1.21.1 and 26.3, not on any Forge client or in a world; released 2026-12-13 as Beta; on 26.x break particles are dark housing instead of lens color except on Forge (w:3)

## Colored light
- [x] 2026.12.6: block light colored with a round falloff and wall shadows, faster with many lights, dimension, stale-wall and Forge 1.19-1.20 glow fixes; checked in a client on NeoForge 1.21.1, NeoForge 26.3 and Forge 1.20.1; no Fabric, 26.1.2, 26.2 or 26.4 client run (w:4)
- [x] 2026.12.6 live: tag pushed, GitHub prerelease and 21 jars uploaded to CurseForge as Beta (file ids 10368405-10368426) (w:1)
- [~] 2026.12.7: OptiFine shader packs turn the built-in color off, LED bars have color with Shimmer, block.properties for Complementary; compiled and checked against upstream sources, not tried in a client with OptiFine, Shimmer or a shader pack (w:2)
- [x] 2026.12.7 live: tag pushed, GitHub prerelease and 21 jars uploaded to CurseForge as Beta (file ids 10370581-10370606) (w:1)

## Rotation (issue 1)
- [x] 2026.12.8: turn placed lights with the Screwdriver and the rotate key, forward arrow on the ghost, rebindable key, structure rotate and mirror, guide book text; all 21 jars built, checked in a client on NeoForge 26.3, key registration also on Fabric 1.20.1 and 26.3 and Forge 26.3 (w:3)
- [x] 2026.12.8: LED bar state tables worked out on demand on 1.19.2 to 1.21.1; in Fabric, Forge and NeoForge 1.19.2 to 1.21.1 test servers the bar step went from 49-116 s to 2-7 s; 60 saved bars read back identical on Fabric 1.19.2/1.20.1; real FerriteCore checked on NeoForge 1.21.1, Fabric 1.20.1 and installed Forge 1.19.2 and 1.20.1 servers (w:4)
- [x] 2026.12.8: NeoForge 1.21.1 dedicated server no longer crashes at startup (w:2)
- [x] 2026.12.8: all 108 recipes load on 1.21.1 (NeoForge and Fabric servers; Forge jar checked by contents) (w:2)
- [x] 2026.12.8: Forge 1.19.2 to 1.21.1 dedicated servers no longer crash at startup; saved bars identical on Forge 1.19.2/1.20.1 (w:2)
- [x] LED bar on 26.x: effect in the block entity, end caps worked out while drawing, 479,232 states to 19,968; 573 MB to 367 MB in the same client scene on Forge 26.1.2; bars from a 2026.12.8 world right on server and client in all 12 builds; pictures identical to 2026.12.8 on Forge 26.1.2 (w:4)
- [x] gate-fixes merged: Forge 26.2 on 65.1.10 (65.1.7 crashes servers), recolor recipes on 1.19.2 to 1.20.1, deprecated Forge calls; server start and client join checked on Forge 26.2 (w:2)
- [x] 2026.12.9 released: GitHub release (Latest) and 19 CurseForge uploads as Release; Fabric and NeoForge 1.21.1 stay at 2026.12.8 (w:1)
- [ ] 2026.12.9 files approved and listed on CurseForge (w:1)
- [x] Wiki controls page: rotation while placing and on placed lights, rebindable key; live (w:1)
- [x] 2026.12.8 released: GitHub release (Latest) and 21 CurseForge uploads as Release; issue 1 answered (w:1)
- [x] 2026.12.8 files approved and listed on CurseForge (w:1)
