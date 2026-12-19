gamerule randomTickSpeed 0
gamerule doWeatherCycle false
gamerule doMobSpawning false
weather clear
fill -45 -60 -16 0 -45 12 air
fill 1 -60 -16 45 -45 12 air
fill -45 -61 -16 45 -61 12 grass_block
fill -22 -61 -6 40 -61 -4 dirt_path
fill -1 -61 -12 1 -61 -7 dirt_path
# field: four ripe plots with a water row behind
fill 21 -61 0 37 -61 4 grass_block
fill 21 -61 5 37 -61 5 water
fill 38 -61 0 38 -61 5 stone_bricks
fill 20 -61 0 20 -61 5 stone_bricks
fill 21 -61 6 37 -61 6 stone_bricks
fill 35 -60 0 37 -60 4 tfc:wild_crop/wheat[mature=true]
fill 31 -60 0 33 -60 4 tfc:wild_crop/barley[mature=true]
fill 27 -60 0 29 -60 4 tfc:wild_crop/rye[mature=true]
fill 23 -60 0 25 -60 4 tfc:wild_crop/oat[mature=true]
setblock 36 -60 -2 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"Wheat"','""','""']}}
setblock 32 -60 -2 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"Barley"','""','""']}}
setblock 28 -60 -2 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"Rye"','""','""']}}
setblock 24 -60 -2 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"Oats"','""','""']}}
setblock 30 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Ripe field"','"Break crops,"','"then cut the"','"wheat: knife"']}}
setblock 29 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Fresh grain"','"to compare"','"with the OLD"','"chests"']}}
setblock 26 -60 -2 chest[facing=north]{CustomName:'"Knives"',Items:[{Slot:0b,id:"tfc:stone/knife/sedimentary",count:1},{Slot:1b,id:"tfc:stone/knife/sedimentary",count:1}]}
# millstone (wheat)
setblock 14 -60 1 create:creative_motor[facing=up]
setblock 14 -59 1 create:millstone
setblock 15 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"MILLSTONE"','"wheat grain"','"to wheat"','"flour"']}}
setblock 14 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Throw grain"','"(Q) on top."','"Right-click"','"to take flour"']}}
setblock 13 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Flour keeps"','"the grain age."','"Compare the"','"two chests"']}}
# crushing wheels (barley)
setblock 7 -59 0 create:creative_motor[facing=south]
setblock 5 -59 2 create:creative_motor[facing=north]
setblock 7 -59 1 create:crushing_wheel[axis=z]
setblock 5 -59 1 create:crushing_wheel[axis=z]
setblock 6 -60 1 create:depot
setblock 7 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"CRUSHING"','"WHEELS"','"barley grain"','"to flour"']}}
setblock 6 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Throw grain"','"(Q) between"','"the wheels."','"Flour: depot"']}}
setblock 5 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Test recipe"','"of this dev"','"build. Flour"','"stays as old"']}}
# fan washing (rye)
setblock -1 -60 1 create:creative_motor[facing=west]
setblock -2 -60 1 create:encased_fan[facing=west]
setblock -3 -60 1 water
setblock -3 -60 0 glass
setblock -3 -60 2 glass
setblock -4 -60 1 create:depot
setblock -5 -60 1 create:depot
setblock -2 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"FAN WASHING"','"rye grain"','"to rye flour"','""']}}
setblock -3 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Put grain on"','"a depot past"','"the water."','"Test recipe"']}}
setblock -4 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Also fans:"','"smoking and"','"haunting keep"','"the age"']}}
# mixer (oats + maize)
setblock -11 -60 1 create:basin
setblock -11 -58 1 create:mechanical_mixer
setblock -12 -58 1 create:cogwheel[axis=y]
setblock -12 -57 1 create:creative_motor[facing=down]{ScrollValue:64}
setblock -10 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"MIXER"','"oat + maize"','"grain to"','"oat flour"']}}
setblock -11 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Throw both"','"(Q) in basin."','"Right-click"','"to take flour"']}}
setblock -12 -60 -3 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Two inputs:"','"flour takes"','"the OLDEST"','"input age"']}}
# welcome board
setblock 1 -60 -8 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"CREATE:"','"FIRMA MOLA"','""','"by Travelboy22"']}}
setblock 0 -60 -8 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Create machines"','"keep TFC food"','"freshness: old"','"in, old out"']}}
setblock -1 -60 -8 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Each station:"','"OLD chest left"','"FRESH chest"','"right"']}}
setblock -2 -60 -8 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['"Hover food to"','"see when it"','"expires. Field"','"on the left"']}}
setworldspawn 0 -60 -11
