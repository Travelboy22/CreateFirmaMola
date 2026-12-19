# Showcase world builder

Datapack that builds the "Create: Firma Mola Showcase" dev world on a flat creative world.

1. Copy `firmamola_showcase` into the world's `datapacks` folder and run `/reload`.
2. `/function firmamola_showcase:build` builds the field, the four stations and the signs.
3. Skip time forward (for example `/time add 600000`), give yourself one grain and read its
   `tfc:food` creation date, then fill the chests with grain two months older and fresh:
   `/function firmamola_showcase:fill {old:<date - 384000>,fresh:<date>}`

The stations use the gametest recipes (createfirmamola_test), so build it in the dev client.
The field uses TFC wild crops on grass: farm crops die when time is skipped.
The mixer motor runs at 64 RPM because the mixer needs medium speed.
