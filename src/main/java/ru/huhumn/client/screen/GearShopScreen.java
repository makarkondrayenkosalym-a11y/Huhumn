package ru.huhumn.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.career.CareerProgression;
import ru.huhumn.network.ContractBoardRequestPacket;
import ru.huhumn.network.GearPurchasePacket;
import java.util.ArrayList;
import java.util.List;

public final class GearShopScreen extends Screen {
    private static final int PANEL=0xF0171B20,CARD=0xFF252C33,HOVER=0xFF303A43,GOLD=0xFFB08A55,MUTED=0xFF9FA8B2;
    private record GearEntry(String id,Item item,int price,int requiredXp){}
    private static final List<GearEntry> GEAR=List.of(
        new GearEntry("tactical_helmet",Huhumn.TACTICAL_HELMET.get(),75,0),
        new GearEntry("combat_boots",Huhumn.COMBAT_BOOTS.get(),110,CareerProgression.thresholdForRank(1)),
        new GearEntry("field_trousers",Huhumn.FIELD_TROUSERS.get(),150,CareerProgression.thresholdForRank(2)),
        new GearEntry("ballistic_vest",Huhumn.BALLISTIC_VEST.get(),280,CareerProgression.thresholdForRank(3)));
    private static CareerManager.Board cachedBoard;
    private CareerManager.Board board;
    private boolean receivedServerData;
    private final List<Button> buyButtons=new ArrayList<>();

    public GearShopScreen(CareerManager.Board initial){
        super(Component.translatable("gui.huhumn.gear.title"));
        board=initial!=null?initial:emptyBoard();receivedServerData=initial!=null;cachedBoard=board;
    }
    private static CareerManager.Board emptyBoard(){return new CareerManager.Board(List.of(),null,"",0,0,0,0,0,0,0,0);}
    public static void clearCache(){cachedBoard=null;}
    public static void receive(CareerManager.Board next){
        cachedBoard=next;
        if(Minecraft.getInstance().screen instanceof GearShopScreen s){
            s.board=next;s.receivedServerData=true;s.updateButtons();
        }
    }
    private int panelWidth(){return Math.max(1,Math.min(540,width-16));}
    private int panelHeight(){return Math.max(120,Math.min(360,height-12));}
    @Override protected void init(){
        buyButtons.clear();int pw=panelWidth(),left=(width-pw)/2,top=(height-panelHeight())/2;
        boolean one=pw<390;int cols=one?1:2,gap=8,cw=(pw-24-gap*(cols-1))/cols,ch=one?54:91,grid=top+76;
        int bw=Math.max(58,Math.min(78,cw/3));
        for(int i=0;i<GEAR.size();i++){
            GearEntry e=GEAR.get(i);int col=i%cols,row=i/cols,x=left+12+col*(cw+gap),y=grid+row*(ch+gap);
            int by=one?y+18:y+65;
            buyButtons.add(addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.gear.buy"),
                b->Huhumn.NETWORK.sendToServer(new GearPurchasePacket(e.id())))
                .bounds(x+cw-bw-7,by,bw,18).build()));
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.gear.supplies"),
            b->Minecraft.getInstance().setScreen(new SupplyShopScreen(board)))
            .bounds(width/2-104,height-29,100,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.gear.back"),
            b->Minecraft.getInstance().setScreen(new ContractBoardScreen()))
            .bounds(width/2+4,height-29,100,20).build());
        if(cachedBoard!=null&&!receivedServerData){board=cachedBoard;receivedServerData=true;}
        updateButtons();requestBoard();
    }
    private void requestBoard(){if(Minecraft.getInstance().player!=null)Huhumn.NETWORK.sendToServer(new ContractBoardRequestPacket());}
    private void updateButtons(){
        boolean creative=Minecraft.getInstance().player!=null&&Minecraft.getInstance().player.getAbilities().instabuild;
        for(int i=0;i<buyButtons.size()&&i<GEAR.size();i++){
            GearEntry e=GEAR.get(i);buyButtons.get(i).active=receivedServerData&&(creative||
                (board.experience()>=e.requiredXp()&&board.credits()>=e.price()));
        }
    }
    @Override public void render(GuiGraphics g,int mx,int my,float pt){
        renderBackground(g);int pw=panelWidth(),ph=panelHeight(),left=(width-pw)/2,top=(height-ph)/2,right=left+pw;
        g.fill(left,top,right,top+ph,PANEL);g.fill(left,top,right,top+2,GOLD);
        g.drawString(font,title,left+14,top+10,0xFFF2E8D8,false);
        g.drawString(font,Component.translatable("gui.huhumn.gear.subtitle"),left+14,top+25,MUTED,false);
        String rn=Component.translatable(CareerProgression.rankTranslationKey(board.experience())).getString();
        String balance=Component.translatable("gui.huhumn.gear.balance",board.credits()).getString();
        g.drawString(font,Component.translatable("gui.huhumn.gear.rank",rn),left+14,top+43,0xFFD5C19A,false);
        g.drawString(font,balance,right-14-font.width(balance),top+43,0xFFE0C28A,false);
        int bx=left+14,by=top+58,bw=pw-28;g.fill(bx,by,bx+bw,by+4,0xFF090D11);
        int filled=Math.max(0,Math.min(bw,Math.round(bw*CareerProgression.progress(board.experience()))));
        if(filled>0)g.fill(bx,by,bx+filled,by+4,GOLD);
        boolean one=pw<390;int cols=one?1:2,gap=8,cw=(pw-24-gap*(cols-1))/cols,ch=one?54:91,grid=top+76;
        for(int i=0;i<GEAR.size();i++){
            GearEntry e=GEAR.get(i);int col=i%cols,row=i/cols,x=left+12+col*(cw+gap),y=grid+row*(ch+gap);
            if(y+ch>top+ph-35)continue;
            boolean hot=mx>=x&&mx<=x+cw&&my>=y&&my<=y+ch;
            g.fill(x,y,x+cw,y+ch,hot?HOVER:CARD);g.fill(x,y,x+2,y+ch,0xFF65764E);
            g.renderItem(new ItemStack(e.item()),x+8,y+(one?13:25));
            int tx=x+38,tw=Math.max(1,cw-112);
            String nm=Component.translatable("item.huhumn."+e.id()).getString();
            String desc=Component.translatable("gui.huhumn.gear.description."+e.id()).getString();
            g.drawString(font,font.plainSubstrByWidth(nm,tw),tx,y+7,0xFFF3F0EA,false);
            g.drawString(font,font.plainSubstrByWidth(desc,tw),tx,y+21,MUTED,false);
            boolean creative=Minecraft.getInstance().player!=null&&Minecraft.getInstance().player.getAbilities().instabuild;
            boolean unlocked=board.experience()>=e.requiredXp()||creative,affordable=board.credits()>=e.price()||creative;
            String state=!receivedServerData?Component.translatable("gui.huhumn.contracts.loading").getString():
                !unlocked?Component.translatable("gui.huhumn.gear.unlock",e.requiredXp()).getString():
                !affordable?Component.translatable("gui.huhumn.gear.low_credits").getString():
                Component.translatable("gui.huhumn.gear.price",e.price()).getString();
            g.drawString(font,font.plainSubstrByWidth(state,tw),tx,one?y+36:y+43,
                unlocked&&affordable?0xFFD9C18F:0xFFD07E70,false);
        }
        super.render(g,mx,my,pt);
    }
    @Override public void onClose(){Minecraft.getInstance().setScreen(new ContractBoardScreen());}
    @Override public boolean isPauseScreen(){return false;}
}
