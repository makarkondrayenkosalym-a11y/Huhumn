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
import ru.huhumn.network.ContractBoardRequestPacket;
import ru.huhumn.network.GearPurchasePacket;

/** Small, responsive side-counter for non-combat city-life supplies. */
public final class SupplyShopScreen extends Screen {
    private static final int PANEL=0xF0171B20, CARD=0xFF252C33, GOLD=0xFFB08A55, MUTED=0xFF9FA8B2;
    private static final int CIGARETTE_PRICE=22, COFFEE_PRICE=12, NEWSPAPER_PRICE=5;
    private static CareerManager.Board cachedBoard;
    private CareerManager.Board board;
    private boolean receivedServerData;
    private Button cigaretteButton, coffeeButton, newspaperButton;

    public SupplyShopScreen(CareerManager.Board initial) {
        super(Component.translatable("gui.huhumn.supplies.title"));
        board=initial!=null?initial:emptyBoard();
        receivedServerData=initial!=null;
        cachedBoard=board;
    }
    private static CareerManager.Board emptyBoard() {
        return new CareerManager.Board(java.util.List.of(),null,"",0,0,0,0,0,0,0,0);
    }
    public static void clearCache(){cachedBoard=null;}
    public static void receive(CareerManager.Board next) {
        cachedBoard=next;
        if(Minecraft.getInstance().screen instanceof SupplyShopScreen screen) {
            screen.board=next;screen.receivedServerData=true;screen.updateButtons();
        }
    }

    @Override protected void init() {
        int panelWidth=Math.max(300,Math.min(420,width-16)),left=(width-panelWidth)/2;
        int panelHeight=Math.max(186,Math.min(228,height-12)),top=(height-panelHeight)/2;
        int cardTop=top+55,buttonX=left+panelWidth-70;
        cigaretteButton=addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.supplies.buy"),
                b->Huhumn.NETWORK.sendToServer(new GearPurchasePacket("cigarette")))
                .bounds(buttonX,cardTop+10,58,18).build());
        coffeeButton=addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.supplies.buy"),
                b->Huhumn.NETWORK.sendToServer(new GearPurchasePacket("coffee")))
                .bounds(buttonX,cardTop+52,58,18).build());
        newspaperButton=addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.supplies.buy"),
                b->Huhumn.NETWORK.sendToServer(new GearPurchasePacket("newspaper")))
                .bounds(buttonX,cardTop+94,58,18).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.supplies.back"),
                b->Minecraft.getInstance().setScreen(new GearShopScreen(board)))
                .bounds(left+12,height-29,96,20).build());
        if(cachedBoard!=null&&!receivedServerData){board=cachedBoard;receivedServerData=true;}
        updateButtons();
        if(Minecraft.getInstance().player!=null)Huhumn.NETWORK.sendToServer(new ContractBoardRequestPacket());
    }

    private void updateButtons() {
        boolean creative=Minecraft.getInstance().player!=null&&Minecraft.getInstance().player.getAbilities().instabuild;
        if(cigaretteButton!=null)cigaretteButton.active=receivedServerData&&(creative||board.credits()>=CIGARETTE_PRICE);
        if(coffeeButton!=null)coffeeButton.active=receivedServerData&&(creative||board.credits()>=COFFEE_PRICE);
        if(newspaperButton!=null)newspaperButton.active=receivedServerData&&(creative||board.credits()>=NEWSPAPER_PRICE);
    }

    private void drawOffer(GuiGraphics g,int left,int right,int y,Item item,String titleKey,String descKey,int price) {
        g.fill(left+12,y,right-12,y+39,CARD);
        g.fill(left+12,y,left+14,y+39,0xFF65764E);
        g.renderItem(new ItemStack(item),left+22,y+10);
        g.drawString(font,Component.translatable(titleKey),left+49,y+4,0xFFF3F0EA,false);
        g.drawString(font,Component.translatable(descKey),left+49,y+16,0xFFBEC5CE,false);
        String cost=Component.translatable("gui.huhumn.supplies.price",price).getString();
        g.drawString(font,cost,left+49,y+28,0xFFD9C18F,false);
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        renderBackground(g);
        int panelWidth=Math.max(300,Math.min(420,width-16)),panelHeight=Math.max(186,Math.min(228,height-12));
        int left=(width-panelWidth)/2,top=(height-panelHeight)/2,right=left+panelWidth;
        g.fill(left,top,right,top+panelHeight,PANEL);g.fill(left,top,right,top+2,GOLD);
        g.drawString(font,title,left+14,top+8,0xFFF2E8D8,false);
        g.drawString(font,Component.translatable("gui.huhumn.supplies.subtitle"),left+14,top+22,MUTED,false);
        String balance=Component.translatable("gui.huhumn.gear.balance",board.credits()).getString();
        g.drawString(font,balance,right-14-font.width(balance),top+38,0xFFE0C28A,false);
        int y=top+55;
        drawOffer(g,left,right,y,Huhumn.CIGARETTE.get(),"item.huhumn.cigarette","gui.huhumn.supplies.cigarette_desc",CIGARETTE_PRICE);
        drawOffer(g,left,right,y+42,Huhumn.COFFEE.get(),"item.huhumn.coffee","gui.huhumn.supplies.coffee_desc",COFFEE_PRICE);
        drawOffer(g,left,right,y+84,Huhumn.CITY_NEWSPAPER.get(),"item.huhumn.newspaper","gui.huhumn.supplies.newspaper_desc",NEWSPAPER_PRICE);
        String status=!receivedServerData?Component.translatable("gui.huhumn.contracts.loading").getString()
                :Component.translatable("gui.huhumn.supplies.ready").getString();
        g.drawString(font,status,left+22,top+185,receivedServerData?0xFF9EBB87:0xFFD0B178,false);
        super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public void onClose(){Minecraft.getInstance().setScreen(new GearShopScreen(board));}
    @Override public boolean isPauseScreen(){return false;}
}
