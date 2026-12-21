package com.indianbrains.seermaithamizh.constants;

public class KeyConstants {
    public static final int VOWEL_A = 2949; // அ [U+0B85]
    public static final int VOWEL_AA = 2950; // ஆ [U+0B86]
    public static final int VOWEL_I = 2951; // இ [U+0B87]
    public static final int VOWEL_II = 2952; // ஈ [U+0B88]
    public static final int VOWEL_U = 2953; // உ [U+0B89]
    public static final int VOWEL_UU = 2954; // ஊ [U+0B8A]
    public static final int VOWEL_E = 2958; // எ [U+0B8E]
    public static final int VOWEL_EE = 2959; // ஏ [U+0B8F]
    public static final int VOWEL_AI = 2960; // ஐ [U+0B90]
    public static final int VOWEL_O = 2962; // ஒ [U+0B92]
    public static final int VOWEL_OO = 2963; // ஓ [U+0B93]
    public static final int VOWEL_AH = 2947; // ஃ [U+0B83]

    public static final int VOWEL_SIGN_MEI = 3021; // ் [U+0BCD]
    public static final int VOWEL_SIGN_AA = 3006; // ா [U+0BBE]
    public static final int VOWEL_SIGN_I = 3007; // ி [U+0BBF]
    public static final int VOWEL_SIGN_II = 3008; // ீ [U+0BC0]
    public static final int VOWEL_SIGN_U = 3009; // ு [U+0BC1]
    public static final int VOWEL_SIGN_UU = 3010; // ூ [U+0BC2]
    public static final int VOWEL_SIGN_E = 3014; // ெ [U+0BC6]
    public static final int VOWEL_SIGN_EE = 3015; // ே [U+0BC7]
    public static final int VOWEL_SIGN_AI = 3016; // ை [U+0BC8]
    public static final int VOWEL_SIGN_O = 3018; // ொ [U+0BCA]
    public static final int VOWEL_SIGN_OO = 3019; // ோ [U+0BCB]
    public static final int VOWEL_SIGN_AU = 3020; // ௌ [U+0BCC]

    public static final int CONSONANT_KA = 2965; // க [U+0B95]
    public static final int CONSONANT_NGA = 2969; // ங [U+0B99]
    public static final int CONSONANT_CA = 2970; // ச [U+0B9A]
    public static final int CONSONANT_NYA = 2974; // ஞ [U+0B9E]
    public static final int CONSONANT_TTA = 2975; // ட [U+0B9F]
    public static final int CONSONANT_NNA = 2979; // ண [U+0BA3]
    public static final int CONSONANT_TA = 2980; // த [U+0BA4]
    public static final int CONSONANT_NA = 2984; // ந [U+0BA8]
    public static final int CONSONANT_PA = 2986; // ப [U+0BAA]
    public static final int CONSONANT_MA = 2990; // ம [U+0BAE]
    public static final int CONSONANT_YA = 2991; // ய [U+0BAF]
    public static final int CONSONANT_RA = 2992; // ர [U+0BB0]
    public static final int CONSONANT_LA = 2994; // ல [U+0BB2]
    public static final int CONSONANT_VA = 2997; // வ [U+0BB5]
    public static final int CONSONANT_LLLA = 2996; // ழ [U+0BB4]
    public static final int CONSONANT_LLA = 2995; // ள [U+0BB3]
    public static final int CONSONANT_RRA = 2993; // ற [U+0BB1]
    public static final int CONSONANT_NNNA = 2985; // ன [U+0BA9]

    public static final int CONSONANT_SSA = 2999; // ஷ [U+0BB7]
    public static final int CONSONANT_SA = 3000; // ஸ [U+0BB8]
    public static final int CONSONANT_JA = 2972; // ஜ [U+0B9C]
    public static final int CONSONANT_HA = 3001; // ஹ [U+0BB9]
    public static final int CONSONANT_KSHA = 3002; // Unreserved [U+0BBA]
    public static final int CONSONANT_SRI = 3003; // Unreserved [U+0BBB]
    public static final int SYMBOL_KURIL = 797; // [U+031D]
    public static final int SYMBOL_NEDIL = 798; // [U+031E]

    public static final int SWITCH_LANGUAGE = 1;
    public static final int SWITCH_SYMBOL = 2;
    public static final int SWITCH_BACK = 3;
    public static final int SWITCH_RETURN = 4;
    public static final int ASCII_SPACE = 32;
    public static final int ASCII_COMMA = 44;
    public static final int ASCII_DOT = 46;

    public static final String STRING_AH = String.valueOf((char) CONSONANT_KA) + (char) VOWEL_SIGN_MEI + (char) SYMBOL_NEDIL;
    public static final String STRING_SSA = String.valueOf((char) CONSONANT_CA) + (char) SYMBOL_KURIL;
    public static final String STRING_JA = String.valueOf((char) CONSONANT_CA) + (char) SYMBOL_NEDIL;
    public static final String STRING_HA = String.valueOf((char) CONSONANT_KA) + (char) SYMBOL_KURIL;
    public static final String STRING_KSHA = String.valueOf((char) CONSONANT_KA) + (char) VOWEL_SIGN_MEI + (char) CONSONANT_CA + (char) SYMBOL_KURIL;
    public static final String STRING_SRI = String.valueOf((char) CONSONANT_CA) + (char) VOWEL_SIGN_MEI + (char) SYMBOL_KURIL + (char) CONSONANT_RA + (char) VOWEL_SIGN_II;
}
