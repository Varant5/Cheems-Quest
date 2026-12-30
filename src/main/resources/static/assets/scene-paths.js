export const SCENE_PATHS = {
    CHEEMS_DOGHOUSE: {
        perspective: [33, 0.5, 95, 1.1],
        home: "b",
        nodes: {n: [50, 33], a: [50, 55], b: [52, 68], s: [53, 95], c: [60, 62], d: [72, 58], e: [86, 53], f: [93, 51],
            neighbor: [67, 56], shop: [33, 62], bench: [36, 84]},
        links: [["n", "a"], ["a", "b"], ["b", "s"], ["b", "c"], ["c", "d"], ["d", "e"], ["e", "f"], ["d", "neighbor"],
            ["a", "shop"], ["b", "bench"]]
    },
    KARENS_BASEMENT: {
        nodes: {landing: [14, 52], top: [26, 52], bottom: [40, 74], floor: [50, 82], desk: [70, 78], front: [60, 92]},
        links: [["landing", "top"], ["top", "bottom"], ["bottom", "floor"], ["floor", "desk"], ["floor", "front"]]
    },
    WOW_FOREST: {
        perspective: [30, 0.45, 95, 1.1],
        nodes: {n: [50, 31], a: [48, 45], fork: [45, 57], coat: [32, 54], w: [6, 51], b: [46, 72], s: [50, 92]},
        links: [["n", "a"], ["a", "fork"], ["fork", "coat"], ["coat", "w"], ["fork", "b"], ["b", "s"]]
    },
    MUCH_SWAMP: {
        nodes: {w: [14, 60], ledge: [22, 64], steps: [26, 69], foot: [21, 77], a: [30, 80], b: [45, 80], c: [60, 80],
            d: [70, 74], boards: [80, 71], e: [88, 70]},
        links: [["w", "ledge"], ["ledge", "steps"], ["steps", "foot"], ["foot", "a"], ["a", "b"], ["b", "c"], ["c", "d"],
            ["d", "boards"], ["boards", "e"]]
    },
    SOGGY_GROVE: {
        nodes: {w: [8, 80], a: [28, 80], b: [50, 79], c: [70, 77], e: [90, 77]},
        links: [["w", "a"], ["a", "b"], ["b", "c"], ["c", "e"]]
    },
    BONK_PASS: {
        perspective: [40, 0.4, 95, 1.1],
        nodes: {w: [9, 52], steps: [14, 58], a: [28, 64], fork: [47, 70], up1: [47, 63], up2: [51, 55], up3: [56, 47],
            n: [52, 41], e1: [70, 72], e2: [86, 75], e: [91, 82], s1: [48, 80], s: [47, 89]},
        links: [["w", "steps"], ["steps", "a"], ["a", "fork"], ["fork", "up1"], ["up1", "up2"], ["up2", "up3"], ["up3", "n"],
            ["fork", "e1"], ["e1", "e2"], ["e2", "e"], ["fork", "s1"], ["s1", "s"]]
    },
    BONK_PEAK: {
        perspective: [45, 0.55, 95, 1.1],
        nodes: {s: [50, 90], a: [53, 78], b: [55, 68], c: [65, 58], d: [78, 52], cave: [85, 47]},
        links: [["s", "a"], ["a", "b"], ["b", "c"], ["c", "d"], ["d", "cave"]]
    },
    ECHO_CAVE: {
        nodes: {e: [86, 56], a: [72, 63], b: [55, 66], miner: [42, 58], rails: [27, 54], front: [35, 80]},
        links: [["e", "a"], ["a", "b"], ["b", "miner"], ["miner", "rails"], ["b", "front"]]
    },
    HERMITS_HUT: {
        scale: 1.3,
        spots: {HERMIT_DOGE: "talk"},
        nodes: {door: [69, 63], a: [71, 72], talk: [71, 80], b: [64, 90], hearth: [40, 88]},
        links: [["door", "a"], ["a", "talk"], ["talk", "b"], ["b", "hearth"]]
    },
    BUFF_DOGE_RECEPTION: {
        nodes: {n: [51, 72], hall: [50, 82], s: [50, 93], foot: [33, 80], mid: [27, 62], up: [22, 47], rug: [75, 88],
            office: [91, 80]},
        links: [["n", "hall"], ["hall", "s"], ["hall", "foot"], ["foot", "mid"], ["mid", "up"], ["hall", "rug"],
            ["rug", "office"]]
    },
    BUFF_DOGE_FITNESS: {
        nodes: {down: [17, 88], a: [38, 88], b: [55, 82], c: [72, 66], foot: [86, 62], up: [91, 38]},
        links: [["down", "a"], ["a", "b"], ["b", "c"], ["c", "foot"], ["foot", "up"]]
    },
    BUFF_DOGE_WEIGHT_ROOM: {
        nodes: {lift: [34, 66], a: [44, 73], b: [62, 73], c: [50, 92]},
        links: [["lift", "a"], ["a", "b"], ["a", "c"]]
    },
    BUFF_DOGE_OFFICE: {
        scale: 1.1,
        nodes: {w: [12, 88], a: [30, 86], b: [50, 92], c: [70, 88]},
        links: [["w", "a"], ["a", "b"], ["b", "c"]]
    },
    BUFF_DOGE_BASEMENT: {
        nodes: {up: [50, 56], a: [50, 72], b: [50, 90], left: [30, 80], right: [70, 80]},
        links: [["up", "a"], ["a", "b"], ["a", "left"], ["a", "right"]]
    },
    SHADY_PATH: {
        perspective: [45, 0.6, 95, 1.1],
        nodes: {s: [50, 92], a: [52, 76], b: [42, 68], bridge: [30, 62], w: [17, 56], r1: [70, 60], r2: [77, 45]},
        links: [["s", "a"], ["a", "b"], ["b", "bridge"], ["bridge", "w"], ["a", "r1"], ["r1", "r2"]]
    },
    MOSSY_GLADE: {
        perspective: [38, 0.55, 95, 1.1],
        nodes: {n: [53, 38], a: [50, 58], b: [50, 78], s: [52, 92], e1: [70, 78], e2: [86, 74], door: [89, 66]},
        links: [["n", "a"], ["a", "b"], ["b", "s"], ["b", "e1"], ["e1", "e2"], ["e2", "door"]]
    },
    WOWBRARY_HALL: {
        nodes: {w: [11, 76], wsteps: [18, 86], hall: [50, 86], esteps: [84, 88], e: [88, 80]},
        links: [["w", "wsteps"], ["wsteps", "hall"], ["hall", "esteps"], ["esteps", "e"]]
    },
    ENDLESS_STACKS: {
        nodes: {w: [10, 78], a: [30, 82], c: [50, 80], b: [70, 82], e: [90, 78], aisle: [50, 62]},
        links: [["w", "a"], ["a", "c"], ["c", "b"], ["b", "e"], ["c", "aisle"]]
    },
    READING_ROOM: {
        nodes: {w: [9, 68], a: [30, 72], c: [50, 76], dais: [50, 64], n: [50, 55], s: [50, 92], r: [72, 72]},
        links: [["w", "a"], ["a", "c"], ["c", "dais"], ["dais", "n"], ["c", "s"], ["c", "r"]]
    },
    FORBIDDEN_SECTION: {
        nodes: {s: [37, 84], a: [45, 74], b: [60, 72], arch: [65, 66]},
        links: [["s", "a"], ["a", "b"], ["b", "arch"]]
    },
    VILLAGE_GATE: {
        perspective: [42, 0.6, 95, 1.1],
        nodes: {n: [34, 42], a: [42, 50], b: [50, 62], c: [60, 75], d: [78, 83], e: [92, 89], bench: [60, 46]},
        links: [["n", "a"], ["a", "b"], ["b", "c"], ["c", "d"], ["d", "e"], ["a", "bench"]]
    },
    VILLAGE_SQUARE: {
        nodes: {w: [8, 63], lane: [24, 66], left: [38, 63], top: [55, 46], right: [73, 62], bottom: [55, 76],
            corner: [41, 80], s: [38, 88]},
        links: [["w", "lane"], ["lane", "left"], ["left", "top"], ["top", "right"], ["right", "bottom"],
            ["bottom", "left"], ["bottom", "corner"], ["left", "corner"], ["corner", "s"]]
    },
    VILLAGE_ALLEY: {
        nodes: {c: [45, 66], hooded: [45, 60], west: [33, 68], hatch: [26, 76], r1: [58, 74], r2: [68, 84], e: [74, 90]},
        links: [["c", "hooded"], ["c", "west"], ["west", "hatch"], ["c", "r1"], ["r1", "r2"], ["r2", "e"]]
    },
    THIEVES_DEN: {
        nodes: {up: [14, 36], a: [28, 40], b: [50, 36], master: [64, 40], vault: [86, 38], ramp: [33, 52],
            hall: [40, 62], camp: [62, 78]},
        links: [["up", "a"], ["a", "b"], ["b", "master"], ["master", "vault"], ["a", "ramp"], ["ramp", "hall"],
            ["hall", "camp"]]
    },
    MONKS_NOOK: {
        scale: 1.05,
        nodes: {n: [50, 45], steps: [50, 64], c: [45, 80], shelf: [27, 78], tea: [57, 82]},
        links: [["n", "steps"], ["steps", "c"], ["c", "shelf"], ["c", "tea"]]
    }
};
