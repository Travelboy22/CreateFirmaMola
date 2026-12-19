# called with {old:<date>,fresh:<date>}
$setblock 16 -60 -1 chest[facing=north]{CustomName:'"Old wheat grain"',Items:[{Slot:0b,id:"tfc:food/wheat_grain",count:32,components:{"tfc:food":{creation_date:$(old)L}}}]}
$setblock 12 -60 -1 chest[facing=north]{CustomName:'"Fresh wheat grain"',Items:[{Slot:0b,id:"tfc:food/wheat_grain",count:32,components:{"tfc:food":{creation_date:$(fresh)L}}}]}
$setblock 8 -60 -1 chest[facing=north]{CustomName:'"Old barley grain"',Items:[{Slot:0b,id:"tfc:food/barley_grain",count:32,components:{"tfc:food":{creation_date:$(old)L}}}]}
$setblock 4 -60 -1 chest[facing=north]{CustomName:'"Fresh barley grain"',Items:[{Slot:0b,id:"tfc:food/barley_grain",count:32,components:{"tfc:food":{creation_date:$(fresh)L}}}]}
$setblock 0 -60 -1 chest[facing=north]{CustomName:'"Old rye grain"',Items:[{Slot:0b,id:"tfc:food/rye_grain",count:32,components:{"tfc:food":{creation_date:$(old)L}}}]}
$setblock -6 -60 -1 chest[facing=north]{CustomName:'"Fresh rye grain"',Items:[{Slot:0b,id:"tfc:food/rye_grain",count:32,components:{"tfc:food":{creation_date:$(fresh)L}}}]}
$setblock -9 -60 -1 chest[facing=north]{CustomName:'"Old oat and maize grain"',Items:[{Slot:0b,id:"tfc:food/oat_grain",count:32,components:{"tfc:food":{creation_date:$(old)L}}},{Slot:1b,id:"tfc:food/maize_grain",count:32,components:{"tfc:food":{creation_date:$(old)L}}}]}
$setblock -13 -60 -1 chest[facing=north]{CustomName:'"Fresh oat and maize grain"',Items:[{Slot:0b,id:"tfc:food/oat_grain",count:32,components:{"tfc:food":{creation_date:$(fresh)L}}},{Slot:1b,id:"tfc:food/maize_grain",count:32,components:{"tfc:food":{creation_date:$(fresh)L}}}]}
setblock 16 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"OLD"','"grain"','""']}}
setblock 12 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"FRESH"','"grain"','""']}}
setblock 8 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"OLD"','"grain"','""']}}
setblock 4 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"FRESH"','"grain"','""']}}
setblock 0 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"OLD"','"grain"','""']}}
setblock -6 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"FRESH"','"grain"','""']}}
setblock -9 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"OLD"','"grain"','""']}}
setblock -13 -59 -1 oak_sign[rotation=8]{is_waxed:1b,front_text:{messages:['""','"FRESH"','"grain"','""']}}
