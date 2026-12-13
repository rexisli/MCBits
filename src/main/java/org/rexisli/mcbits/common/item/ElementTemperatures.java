package org.rexisli.mcbits.common.item;

import java.util.List;
import java.util.OptionalDouble;

/**
 * 元素单质在 1 atm（101.325 kPa）下的代表熔点和沸点，单位为开尔文（K）。
 * 数据取自 <a href="https://pubchem.ncbi.nlm.nih.gov/rest/pug/periodictable/CSV">NIH PubChem 元素周期表 CSV</a>
 * 的 MeltingPoint 和 BoilingPoint 列。每种元素采用来源表的代表形态，例如磷取白磷。
 * 表中数值保留来源精度，可能包括文献估计值。来源缺失或不适用于常压相变时留空。
 * 氦在常压下不凝固，保留常压沸点。碳（石墨）和砷（灰砷）在常压下升华，
 * 两项均留空。参见 <a href="https://doi.org/10.6028/NIST.TN.2312">NIST 常压相变资料</a>、
 * RSC 元素周期表的 <a href="https://periodic-table.rsc.org/element/6/carbon">碳</a>和
 * <a href="https://periodic-table.rsc.org/element/33/arsenic">砷</a>条目。
 */
public record ElementTemperatures(OptionalDouble meltingK, OptionalDouble boilingK) {
    private static final ElementTemperatures UNKNOWN =
            new ElementTemperatures(OptionalDouble.empty(), OptionalDouble.empty());

    // 按原子序数排列，列表索引为 z - 1。
    private static final List<ElementTemperatures> BY_ATOMIC_NUMBER = List.of(
            meltingAndBoiling(13.81, 20.28), // 1 H
            new ElementTemperatures(OptionalDouble.empty(), OptionalDouble.of(4.22)), // 2 He
            meltingAndBoiling(453.65, 1615), // 3 Li
            meltingAndBoiling(1560, 2744), // 4 Be
            meltingAndBoiling(2348, 4273), // 5 B
            UNKNOWN, // 6 C
            meltingAndBoiling(63.15, 77.36), // 7 N
            meltingAndBoiling(54.36, 90.2), // 8 O
            meltingAndBoiling(53.53, 85.03), // 9 F
            meltingAndBoiling(24.56, 27.07), // 10 Ne
            meltingAndBoiling(370.95, 1156), // 11 Na
            meltingAndBoiling(923, 1363), // 12 Mg
            meltingAndBoiling(933.437, 2792), // 13 Al
            meltingAndBoiling(1687, 3538), // 14 Si
            meltingAndBoiling(317.3, 553.65), // 15 P
            meltingAndBoiling(388.36, 717.75), // 16 S
            meltingAndBoiling(171.65, 239.11), // 17 Cl
            meltingAndBoiling(83.8, 87.3), // 18 Ar
            meltingAndBoiling(336.53, 1032), // 19 K
            meltingAndBoiling(1115, 1757), // 20 Ca
            meltingAndBoiling(1814, 3109), // 21 Sc
            meltingAndBoiling(1941, 3560), // 22 Ti
            meltingAndBoiling(2183, 3680), // 23 V
            meltingAndBoiling(2180, 2944), // 24 Cr
            meltingAndBoiling(1519, 2334), // 25 Mn
            meltingAndBoiling(1811, 3134), // 26 Fe
            meltingAndBoiling(1768, 3200), // 27 Co
            meltingAndBoiling(1728, 3186), // 28 Ni
            meltingAndBoiling(1357.77, 2835), // 29 Cu
            meltingAndBoiling(692.68, 1180), // 30 Zn
            meltingAndBoiling(302.91, 2477), // 31 Ga
            meltingAndBoiling(1211.4, 3106), // 32 Ge
            UNKNOWN, // 33 As
            meltingAndBoiling(493.65, 958), // 34 Se
            meltingAndBoiling(265.95, 331.95), // 35 Br
            meltingAndBoiling(115.79, 119.93), // 36 Kr
            meltingAndBoiling(312.46, 961), // 37 Rb
            meltingAndBoiling(1050, 1655), // 38 Sr
            meltingAndBoiling(1795, 3618), // 39 Y
            meltingAndBoiling(2128, 4682), // 40 Zr
            meltingAndBoiling(2750, 5017), // 41 Nb
            meltingAndBoiling(2896, 4912), // 42 Mo
            meltingAndBoiling(2430, 4538), // 43 Tc
            meltingAndBoiling(2607, 4423), // 44 Ru
            meltingAndBoiling(2237, 3968), // 45 Rh
            meltingAndBoiling(1828.05, 3236), // 46 Pd
            meltingAndBoiling(1234.93, 2435), // 47 Ag
            meltingAndBoiling(594.22, 1040), // 48 Cd
            meltingAndBoiling(429.75, 2345), // 49 In
            meltingAndBoiling(505.08, 2875), // 50 Sn
            meltingAndBoiling(903.78, 1860), // 51 Sb
            meltingAndBoiling(722.66, 1261), // 52 Te
            meltingAndBoiling(386.85, 457.55), // 53 I
            meltingAndBoiling(161.36, 165.03), // 54 Xe
            meltingAndBoiling(301.59, 944), // 55 Cs
            meltingAndBoiling(1000, 2170), // 56 Ba
            meltingAndBoiling(1191, 3737), // 57 La
            meltingAndBoiling(1071, 3697), // 58 Ce
            meltingAndBoiling(1204, 3793), // 59 Pr
            meltingAndBoiling(1294, 3347), // 60 Nd
            meltingAndBoiling(1315, 3273), // 61 Pm
            meltingAndBoiling(1347, 2067), // 62 Sm
            meltingAndBoiling(1095, 1802), // 63 Eu
            meltingAndBoiling(1586, 3546), // 64 Gd
            meltingAndBoiling(1629, 3503), // 65 Tb
            meltingAndBoiling(1685, 2840), // 66 Dy
            meltingAndBoiling(1747, 2973), // 67 Ho
            meltingAndBoiling(1802, 3141), // 68 Er
            meltingAndBoiling(1818, 2223), // 69 Tm
            meltingAndBoiling(1092, 1469), // 70 Yb
            meltingAndBoiling(1936, 3675), // 71 Lu
            meltingAndBoiling(2506, 4876), // 72 Hf
            meltingAndBoiling(3290, 5731), // 73 Ta
            meltingAndBoiling(3695, 5828), // 74 W
            meltingAndBoiling(3459, 5869), // 75 Re
            meltingAndBoiling(3306, 5285), // 76 Os
            meltingAndBoiling(2719, 4701), // 77 Ir
            meltingAndBoiling(2041.55, 4098), // 78 Pt
            meltingAndBoiling(1337.33, 3129), // 79 Au
            meltingAndBoiling(234.32, 629.88), // 80 Hg
            meltingAndBoiling(577, 1746), // 81 Tl
            meltingAndBoiling(600.61, 2022), // 82 Pb
            meltingAndBoiling(544.55, 1837), // 83 Bi
            meltingAndBoiling(527, 1235), // 84 Po
            meltingOnly(575), // 85 At
            meltingAndBoiling(202, 211.45), // 86 Rn
            meltingOnly(300), // 87 Fr
            meltingAndBoiling(973, 1413), // 88 Ra
            meltingAndBoiling(1324, 3471), // 89 Ac
            meltingAndBoiling(2023, 5061), // 90 Th
            meltingOnly(1845), // 91 Pa
            meltingAndBoiling(1408, 4404), // 92 U
            meltingAndBoiling(917, 4175), // 93 Np
            meltingAndBoiling(913, 3501), // 94 Pu
            meltingAndBoiling(1449, 2284), // 95 Am
            meltingAndBoiling(1618, 3400), // 96 Cm
            meltingOnly(1323), // 97 Bk
            meltingOnly(1173), // 98 Cf
            meltingOnly(1133), // 99 Es
            meltingOnly(1800), // 100 Fm
            meltingOnly(1100), // 101 Md
            meltingOnly(1100), // 102 No
            meltingOnly(1900), // 103 Lr
            UNKNOWN, // 104 Rf
            UNKNOWN, // 105 Db
            UNKNOWN, // 106 Sg
            UNKNOWN, // 107 Bh
            UNKNOWN, // 108 Hs
            UNKNOWN, // 109 Mt
            UNKNOWN, // 110 Ds
            UNKNOWN, // 111 Rg
            UNKNOWN, // 112 Cn
            UNKNOWN, // 113 Nh
            UNKNOWN, // 114 Fl
            UNKNOWN, // 115 Mc
            UNKNOWN, // 116 Lv
            UNKNOWN, // 117 Ts
            UNKNOWN // 118 Og
    );

    /** 查询原子序数 1 至 118，超出范围时两项均为空。 */
    public static ElementTemperatures forAtomicNumber(int z) {
        if (z < 1 || z > BY_ATOMIC_NUMBER.size()) {
            return UNKNOWN;
        }
        return BY_ATOMIC_NUMBER.get(z - 1);
    }

    private static ElementTemperatures meltingAndBoiling(double meltingK, double boilingK) {
        return new ElementTemperatures(OptionalDouble.of(meltingK), OptionalDouble.of(boilingK));
    }

    private static ElementTemperatures meltingOnly(double meltingK) {
        return new ElementTemperatures(OptionalDouble.of(meltingK), OptionalDouble.empty());
    }
}
