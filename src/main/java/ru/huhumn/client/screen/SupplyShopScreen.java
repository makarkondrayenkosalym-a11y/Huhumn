package ru.huhumn.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import ru.huhumn.Huhumn;
import ru.huhumn.career.CareerManager;
import ru.huhumn.network.ContractBoardRequestPacket;
import ru.huhumn.network.GearPurchasePacket;

/** Small side-counter for non-combat role-play supplies. */
public final class SupplyShopScreen extends Screen {
    private static final int PANEL=0xF0171B20, CARD=0xFF252C33, GOLD=0xFFB08A55, MUTED=0xFF9FA8B2;
    private static final int CIGARETTE_PRICE=22;

    private static CareerManager.Board cachedBoard;
    private CareerManager.Board board;
    private boolean receivedServerData;
    private Button buyButton;

    public SupplyShopScreen(CareerManager.Board initial) {
        super(Component.translatable("gui.huhumn.supplies.title"));
        board=initial!=null?initial:emptyBoard();
        receivedServerData=initial!=null;
        cachedBoard=board;
    }

    private static CareerManager.Board emptyBoard() {
        return new CareerManager.Board(java.util.List.of(),null,"",0,0,0,0,0,0,0,0);
    }

    public static void clearCache() { cachedBoard=null; }

    public static void receive(CareerManager.Board next) {
        cachedBoard=next;
        if (Minecraft.getInstance().screen instanceof SupplyShopScreen screen) {
            screen.board=next;
            screen.receivedServerData=true;
            screen.updateButton();
        }
    }

    @Override
    protected void init() {
        buyButton=addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.supplies.buy"),
                button->Huhumn.NETWORK.sendToServer(new GearPurchasePacket("cigarette")))
                .bounds(width/2+12,height/2+44,112,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.huhumn.supplies.back"),
                button->Minecraft.getInstance().setScreen(new GearShopScreen(board)))
                .bounds(width/2-112,height-29,96,20).build());
        if(cachedBoard!=null&&!receivedServerData){board=cachedBoard;receivedServerData=true;}
        updateButton();
        if(Minecraft.getInstance().player!=null) {
            Huhumn.NETWORK.sendToServer(new ContractBoardRequestPacket());
        }
    }

    private void updateButton() {
        boolean creative=Minecraft.getInstance().player!=null
                && Minecraft.getInstance().player.getAbilities().instabuild;
        if(buyButton!=null) buyButton.active=receivedServerData&&(creative||board.credits()>=CIGARETTE_PRICE);
    }

    @Override
    public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        renderBackground(g);
        int panelWidth=Math.max(300,Math.min(420,width-16));
        int panelHeight=Math.max(180,Math.min(230,height-12));
        int left=(width-panelWidth)/2,top=(height-panelHeight)/2,right=left+panelWidth;
        g.fill(left,top,right,top+panelHeight,PANEL);
        g.fill(left,top,right,top+2,GOLD);
        g.drawString(font,title,left+14,top+10,0xFFF2E8D8,false);
        g.drawString(font,Component.translatable("gui.huhumn.supplies.subtitle"),
                left+14,top+25,MUTED,false);
        String balance=Component.translatable("gui.huhumn.gear.balance",board.credits()).getString();
        g.drawString(font,balance,right-14-font.width(balance),top+43,0xFFE0C28A,false);

        int cardTop=top+62;
        g.fill(left+12,cardTop,right-12,top+panelHeight-42,CARD);
        g.fill(left+12,cardTop,left+14,top+panelHeight-42,0xFF65764E);
        g.renderItem(new ItemStack(Huhumn.CIGARETTE.get()),left+28,cardTop+22);
        g.drawString(font,Component.translatable("item.huhumn.cigarette"),
                left+66,cardTop+12,0xFFF3F0EA,false);
        g.drawString(font,Component.translatable("gui.huhumn.supplies.description"),
                left+66,cardTop+28,0xFFBEC5CE,false);
        g.drawString(font,Component.translatable("gui.huhumn.supplies.pack_size"),
                left+66,cardTop+44,0xFFD9C18F,false);

        String price=Component.translatable("gui.huhumn.supplies.price",CIGARETTE_PRICE).getString();
        g.drawString(font,price,left+22,top+panelHeight-58,0xFFD5C19A,false);
        boolean enough=board.credits()>=CIGARETTE_PRICE
                ||(Minecraft.getInstance().player!=null&&Minecraft.getInstance().player.getAbilities().instabuild);
        String status=!receivedServerData
                ?Component.translatable("gui.huhumn.contracts.loading").getString()
                :enough?Component.translatable("gui.huhumn.supplies.ready").getString()
                :Component.translatable("gui.huhumn.gear.low_credits").getString();
        g.drawString(font,status,left+22,top+panelHeight-44,enough?0xFF9EBB87:0xFFD07E70,false);
        super.render(g,mouseX,mouseY,partialTick);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(new GearShopScreen(board));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
