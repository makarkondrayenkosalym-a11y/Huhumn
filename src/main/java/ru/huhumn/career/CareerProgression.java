package ru.huhumn.career;

public final class CareerProgression {
    private static final int[] RANK_THRESHOLDS={0,60,150,300,600,1100,1800};
    private static final String[] RANK_IDS={"recruit","runner","contractor","operator","specialist","phantom","legend"};
    private static final int[] CONTRACT_BONUS_PERCENT={0,0,5,8,12,16,20};
    private CareerProgression(){}
    public static int rankIndex(int experience){
        int xp=Math.max(0,experience),index=0;
        for(int i=1;i<RANK_THRESHOLDS.length;i++){if(xp<RANK_THRESHOLDS[i])break;index=i;}
        return index;
    }
    public static int thresholdForRank(int rank){
        return RANK_THRESHOLDS[Math.max(0,Math.min(RANK_THRESHOLDS.length-1,rank))];
    }
    public static int xpToNext(int experience){
        int next=Math.min(RANK_THRESHOLDS.length-1,rankIndex(experience)+1);
        return Math.max(0,RANK_THRESHOLDS[next]-Math.max(0,experience));
    }
    public static float progress(int experience){
        int index=rankIndex(experience);if(index>=RANK_THRESHOLDS.length-1)return 1.0F;
        int start=RANK_THRESHOLDS[index],end=RANK_THRESHOLDS[index+1];
        return Math.max(0.0F,Math.min(1.0F,(Math.max(0,experience)-start)/(float)(end-start)));
    }
    public static String rankTranslationKey(int experience){return "career.huhumn.rank."+RANK_IDS[rankIndex(experience)];}
    public static int contractBonusPercent(int experience){return CONTRACT_BONUS_PERCENT[rankIndex(experience)];}
    public static String perkTranslationKey(int experience){return "career.huhumn.perk."+RANK_IDS[rankIndex(experience)];}
}
