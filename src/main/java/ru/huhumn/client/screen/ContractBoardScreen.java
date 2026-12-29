package ru.huhumn.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.career.CareerProgression;
import ru.huhumn.network.ContractAcceptPacket;
import ru.huhumn.network.ContractBoardRequestPacket;
import ru.huhumn.network.ContractCancelPacket;

import java.util.List;

public final class ContractBoardScreen extends Screen {
    private static final int PANEL=0xF0171B20, CARD=0xFF252C33, HOVER=0xFF303A43;
    private static final int GOLD=0xFFB08A55, MUTED=0xFF9FA8B2, ROW_HEIGHT=42, ROW_STEP=44;
    private static final ResourceLocation RETICLE=new ResourceLocation(Huhumn.MOD_ID,"textures/gui/reticle.png");
    private static final ResourceLocation MEDAL=new ResourceLocation(Huhumn.MOD_ID,"textures/gui/rank_medal.png");
    private static CareerManager.Board lastKnownBoard;
    private CareerManager.Board board=emptyBoard();
    private boolean receivedServerData;
    private Button cancelButton;

    public ContractBoardScreen(){super(Component.translatable("gui.huhumn.contracts.title"));
        if(lastKnownBoard!=null){board=lastKnownBoard;receivedServerData=true;}}
    private static CareerManager.Board emptyBoard(){
        return new CareerManager.Board(List.of(),null,"",0,0,0,0,0,0,0,0,0,false,false,0,0,0,3,0,0);
    }
    public static void clearCachedBoard(){lastKnownBoard=null;GearShopScreen.clearCache();SupplyShopScreen.clearCache();}
    private int panelWidth(){return Math.max(1,Math.min(560,width-16));}
    private int panelHeight(){return Math.max(120,Math.min(360,height-12));}

    @Override protected void init(){
        int pw=panelWidth(), left=(width-pw)/2, by=height-29;
        int bw=Math.max(54,Math.min(92,(pw-42)/4)), gap=5;
        int start=left+(pw-(bw*4+gap*3))/2;
        cancelButton=addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.contracts.cancel_short"),
                b->Huhumn.NETWORK.sendToServer(new ContractCancelPacket()))
                .bounds(start,by,bw,20).build());
        cancelButton.active = receivedServerData && board.activeTarget() != null;
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.contracts.armory"),
                b->Minecraft.getInstance().setScreen(new GearShopScreen(board)))
                .bounds(start+bw+gap,by,bw,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.contracts.refresh"),
                b->requestBoard()).bounds(start+(bw+gap)*2,by,bw,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.contracts.close"),
                b->onClose()).bounds(start+(bw+gap)*3,by,bw,20).build());
        requestBoard();
    }
    private void requestBoard(){
        if(Minecraft.getInstance().player!=null){
            if(!receivedServerData&&lastKnownBoard!=null){board=lastKnownBoard;receivedServerData=true;}
            Huhumn.NETWORK.sendToServer(new ContractBoardRequestPacket());
        }
    }
    public static void receive(CareerManager.Board board) {
        lastKnownBoard = board;
        GearShopScreen.receive(board);
        SupplyShopScreen.receive(board);
        if (Minecraft.getInstance().screen instanceof ContractBoardScreen screen) {
            screen.board = board;
            screen.receivedServerData = true;
            if (screen.cancelButton != null) {
                screen.cancelButton.active = screen.receivedServerData && board.activeTarget() != null;
            }
        }
    }

    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        renderBackground(g);int pw=panelWidth(),ph=panelHeight(),left=(width-pw)/2,top=(height-ph)/2,right=left+pw;
        g.fill(left,top,right,top+ph,PANEL);g.fill(left,top,right,top+2,GOLD);
        g.fill(left,top+2,left+3,top+ph-2,0xFF343E47);
        g.blit(MEDAL,left+13,top+8,0,0,16,16,16,16);
        g.drawString(font,title,left+36,top+8,0xFFF2E8D8,false);
        g.drawString(font,Component.translatable("gui.huhumn.contracts.subtitle"),left+36,top+22,MUTED,false);
        drawStats(g,left,right,top);drawRank(g,left,top,pw);
        if(!receivedServerData){
            g.drawCenteredString(font,Component.translatable("gui.huhumn.contracts.loading"),width/2,top+136,0xFFD5D8DE);
        }else if(board.activeTarget()!=null){renderActive(g,left,right,top);}
        else if(board.offers().isEmpty()){
            g.drawCenteredString(font,Component.translatable("gui.huhumn.contracts.empty"),width/2,top+140,0xFFD5D8DE);
            g.drawCenteredString(font,Component.translatable("gui.huhumn.contracts.empty_hint"),width/2,top+157,MUTED);
        }else{renderOffers(g,mx,my,left,right,top,ph);}
        renderBriefing(g,left,right,top,ph);super.render(g,mx,my,pt);
    }
    private void drawStats(GuiGraphics g,int left,int right,int top){
        int y=top+39;g.fill(left+12,y-2,right-12,y+13,0xFF20262D);
        String stats=Component.translatable("gui.huhumn.contracts.stats",board.experience(),board.credits(),board.completed()).getString();
        g.drawString(font,font.plainSubstrByWidth(stats,right-left-36),left+19,y+1,0xFFD9C69F,false);
        String rec=Component.translatable("gui.huhumn.contracts.records",board.ghost(),board.clean(),board.exposed(),board.failed(),board.abandoned()).getString();
        g.drawString(font,font.plainSubstrByWidth(rec,right-left-28),left+14,top+55,MUTED,false);
    }
    private void drawRank(GuiGraphics g,int left,int top,int pw){
        int xp=board.experience();String rank=Component.translatable(CareerProgression.rankTranslationKey(xp)).getString();
        String label=Component.translatable("gui.huhumn.contracts.rank",rank,
                CareerProgression.xpToNext(xp),board.currentStreak()).getString();
        g.drawString(font,font.plainSubstrByWidth(label,pw-30),left+14,top+70,0xFFD5C19A,false);
        int x=left+14,y=top+82,w=pw-28;g.fill(x,y,x+w,y+4,0xFF090D11);
        int fill=Math.max(0,Math.min(w,Math.round(w*CareerProgression.progress(xp))));
        if(fill>0)g.fill(x,y,x+fill,y+4,GOLD);
        String perk=Component.translatable(CareerProgression.perkTranslationKey(xp)).getString();
        g.drawString(font,font.plainSubstrByWidth(perk,pw-28),left+14,top+91,0xFF9EBB87,false);
    }
    private void renderActive(GuiGraphics g,int left,int right,int top){
        int y=top+106;g.fill(left+12,y,right-12,y+114,CARD);g.fill(left+12,y,left+15,y+114,GOLD);
        g.blit(RETICLE,left+24,y+13,0,0,16,16,16,16);
        g.drawString(font,Component.translatable("gui.huhumn.contracts.active_header"),left+47,y+11,0xFFDCC49C,false);
        g.drawString(font,board.activeName(),left+47,y+29,0xFFF3F0EA,false);
        if (board.activeChallenge() <= 2 || board.activeComplication() != 0) {
            String meta = Component.translatable("gui.huhumn.contracts.active_meta",
                    Component.translatable(CareerManager.tierTranslationKey(board.activeTier())),
                    Component.translatable(CareerManager.challengeTranslationKey(board.activeChallenge())),
                    Component.translatable(CareerManager.activityTranslationKey(board.activeActivityCount())),
                    board.activeActivityCount(),
                    Component.translatable(CareerManager.complicationTranslationKey(board.activeComplication()))).getString();
            g.drawString(font, font.plainSubstrByWidth(meta, right-left-54),
                    left+24, y+43, 0xFFD5C19A, false);
        }
        if(!board.extractionActive()){
            g.drawString(font,Component.translatable("gui.huhumn.contracts.active_hint"),left+24,y+55,0xFFBEC5CE,false);
            g.drawString(font,Component.translatable("gui.huhumn.contracts.active_cancel_hint"),left+24,y+73,MUTED,false);
        }
        if(board.extractionActive()){
            g.drawString(font,Component.translatable("gui.huhumn.contracts.extraction_header"),
                    left+24,y+55,0xFFFFC58C,false);
            g.drawString(font,Component.translatable("gui.huhumn.contracts.extraction_hint"),
                    left+24,y+73,0xFFBEC5CE,false);
            int seconds=(board.extractionTicksRemaining()+19)/20;
            String extraction=Component.translatable("gui.huhumn.contracts.extraction_progress",seconds).getString();
            g.drawString(font,font.plainSubstrByWidth(extraction,right-left-54),
                    left+24,y+87,0xFFFFC58C,false);
            int sx=left+24,sy=y+103,sw=Math.max(1,right-left-48);
            g.fill(sx,sy,sx+sw,sy+4,0xFF11161B);
            int elapsed=Math.max(0,CareerManager.EXTRACTION_TIME_LIMIT_TICKS-board.extractionTicksRemaining());
            int sf=Math.max(0,Math.min(sw,sw*elapsed/CareerManager.EXTRACTION_TIME_LIMIT_TICKS));
            if(sf>0)g.fill(sx,sy,sx+sf,sy+4,0xFFC17A4A);
        }else{
            String stakeout=board.stakeoutComplete()
                    ? Component.translatable("gui.huhumn.contracts.stakeout_ready").getString()
                    : Component.translatable("gui.huhumn.contracts.stakeout_progress",
                            board.stakeoutTicks()*100/CareerManager.STAKEOUT_REQUIRED_TICKS).getString();
            g.drawString(font,font.plainSubstrByWidth(stakeout,right-left-54),
                    left+24,y+87,board.stakeoutComplete()?0xFF9EBB87:0xFFD5C19A,false);
            int sx=left+24,sy=y+103,sw=Math.max(1,right-left-48);
            g.fill(sx,sy,sx+sw,sy+4,0xFF11161B);
            int sf=Math.max(0,Math.min(sw,sw*board.stakeoutTicks()/CareerManager.STAKEOUT_REQUIRED_TICKS));
            if(sf>0)g.fill(sx,sy,sx+sf,sy+4,board.stakeoutComplete()?0xFF9EBB87:GOLD);
        }
    }
    private void renderOffers(GuiGraphics g,int mx,int my,int left,int right,int top,int ph){
        int first=top+104,end=top+ph-82;
        for(int i=0;i<board.offers().size();i++){
            CareerManager.Offer o=board.offers().get(i);int y=first+i*ROW_STEP;if(y+ROW_HEIGHT>end)break;
            boolean hot=mx>=left+12&&mx<=right-12&&my>=y&&my<=y+ROW_HEIGHT;
            g.fill(left+12,y,right-12,y+ROW_HEIGHT,hot?HOVER:CARD);g.fill(left+12,y,left+14,y+ROW_HEIGHT,0xFF82704F);
            g.blit(RETICLE,left+20,y+8,0,0,16,16,16,16);g.drawString(font,o.name(),left+43,y+3,0xFFF3F0EA,false);
            Component gender=Component.translatable(o.female()?"career.huhumn.gender.female":"career.huhumn.gender.male");
            Component body=Component.translatable("career.huhumn.body."+bodyKey(o.bodyType()));
            Component personality=Component.translatable("career.huhumn.personality."+personalityKey(o.personality()));
            String detail=Component.translatable("gui.huhumn.contracts.profile",gender,body,
                    personality,o.distance(),Component.translatable(o.routine().hoursTranslationKey())).getString();
            g.drawString(font,font.plainSubstrByWidth(detail,Math.max(1,right-left-244)),left+43,y+12,MUTED,false);
            String meta = Component.translatable("gui.huhumn.contracts.offer_meta",
                    Component.translatable(CareerManager.tierTranslationKey(o.tier())),
                    Component.translatable(CareerManager.challengeTranslationKey(o.challenge())),
                    CareerManager.challengeRewardPercent(o.challenge())).getString();
            g.drawString(font, font.plainSubstrByWidth(meta, Math.max(1, right-left-244)),
                    left+43, y+22, o.tier() >= 2 ? 0xFFFFCF85 : 0xFF9FA8B2, false);
            String environment = Component.translatable("gui.huhumn.contracts.offer_environment",
                    Component.translatable(CareerManager.activityTranslationKey(o.activityCount())),
                    o.activityCount(),
                    Component.translatable(CareerManager.complicationTranslationKey(o.complication()))).getString();
            g.drawString(font, font.plainSubstrByWidth(environment, Math.max(1, right-left-244)),
                    left+43, y+32, 0xFF9EBB87, false);
            int dx=right-190,ax=right-104;
            g.fill(dx,y+6,dx+78,y+26,mx>=dx&&mx<=dx+78&&my>=y+6&&my<=y+26?0xFF465361:0xFF343D47);
            g.drawCenteredString(font,Component.translatable("gui.huhumn.contracts.dossier"),dx+39,y+12,0xFFE2E5E9);
            g.fill(ax,y+6,ax+92,y+26,mx>=ax&&mx<=ax+92&&my>=y+6&&my<=y+26?0xFF92764F:0xFF66533A);
            g.drawCenteredString(font,Component.translatable("gui.huhumn.contracts.accept",o.reward()),ax+46,y+12,0xFFFFE6BD);
        }
    }
    private void renderBriefing(GuiGraphics g,int left,int right,int top,int ph){
        int y=top+ph-64;if(y<top+224)return;
        g.fill(left+12,y,right-12,y+35,0xFF20262D);g.fill(left+12,y,left+14,y+35,0xFF65764E);
        g.drawString(font,Component.translatable("gui.huhumn.contracts.briefing_title"),left+22,y+5,0xFFD3C39D,false);
        String s=Component.translatable("gui.huhumn.contracts.briefing").getString();
        g.drawString(font,font.plainSubstrByWidth(s,Math.max(1,right-left-42)),left+22,y+19,MUTED,false);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(super.mouseClicked(mx,my,button))return true;
        if(button!=0||!receivedServerData||board.activeTarget()!=null)return false;
        int left=(width-panelWidth())/2,right=left+panelWidth(),ph=panelHeight(),top=(height-ph)/2;
        int first=top+104,end=top+ph-82;
        for(int i=0;i<board.offers().size();i++){
            CareerManager.Offer o=board.offers().get(i);int y=first+i*ROW_STEP;if(y+ROW_HEIGHT>end)break;
            if(my<y||my>y+ROW_HEIGHT)continue;
            int dx=right-190,ax=right-104;
            if(mx>=dx&&mx<=dx+78){Minecraft.getInstance().setScreen(new TargetDossierScreen(o));return true;}
            if(mx>=ax&&mx<=ax+92){Huhumn.NETWORK.sendToServer(new ContractAcceptPacket(o.id()));return true;}
            if(mx>=left+12&&mx<dx){Minecraft.getInstance().setScreen(new TargetDossierScreen(o));return true;}
        }
        return false;
    }
    private static String bodyKey(int id){return switch(id){case 1->"average";case 2->"full";case 3->"athletic";case 4->"muscular";default->"slim";};}
    private static String personalityKey(int id){return switch(id){case 1->"friendly";case 2->"nervous";case 3->"bold";case 4->"lazy";case 5->"curious";default->"calm";};}
    @Override public boolean isPauseScreen(){return false;}
}
