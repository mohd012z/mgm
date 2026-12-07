package com.msa.mgmobserve;
import java.util.*;
/** Local landing annotations; never infer an actual board tile from dice alone. */
public final class LandingTile {
 public static final String[] CATEGORIES={"GO","Property","Railroad","Chance","Community Chest","Jail / Visiting","Free Parking","Go to Jail","Tax","Utility","Other visible tile"};
 public static boolean valid(String s){return s!=null&&Arrays.asList(CATEGORIES).contains(s);}
 public static int advance(int current,int a,int b,int size){if(size<2||size>100||current<0||current>=size||a<1||a>6||b<1||b>6)throw new IllegalArgumentException("Invalid simulated board move");return (current+a+b)%size;}
 public static String reference40(int i){if(i<0||i>=40)throw new IllegalArgumentException("Invalid reference index");switch(i){case 0:return "GO";case 10:return "Jail / Visiting";case 20:return "Free Parking";case 30:return "Go to Jail";case 5:case 15:case 25:case 35:return "Railroad";case 7:case 22:case 36:return "Chance";case 2:case 17:case 33:return "Community Chest";case 4:case 38:return "Tax";case 12:case 28:return "Utility";default:return "Property";}}
 private LandingTile(){}
}