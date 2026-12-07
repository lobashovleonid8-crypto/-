import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class S extends JPanel implements KeyListener, Runnable {
    static final int W=400,H=400,T=20;
    LinkedList<int[]> s=new LinkedList<>();
    int[] f=new int[2];
    int dx=T,dy=0,sc=0;
    boolean over=false;
    Random r=new Random();
    Thread th;

    S(){
        setPreferredSize(new Dimension(W,H));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        reset();
        th=new Thread(this);
        th.start();
    }

    void reset(){
        s.clear(); s.add(new int[]{200,200}); s.add(new int[]{180,200}); s.add(new int[]{160,200});
        dx=T;dy=0;sc=0;over=false;nf();
    }

    void nf(){
        do{ f[0]=r.nextInt(W/T)*T; f[1]=r.nextInt(H/T)*T; }
        while(s.stream().anyMatch(p->p[0]==f[0]&&p[1]==f[1]));
    }

    public void run(){
        while(true){
            try{ Thread.sleep(120); }catch(InterruptedException e){ return; }
            if(over) continue;
            int[] h=s.getFirst();
            int nx=h[0]+dx, ny=h[1]+dy;
            if(nx<0||ny<0||nx>=W||ny>=H||s.stream().anyMatch(p->p[0]==nx&&p[1]==ny)){
                over=true; repaint(); continue;
            }
            s.addFirst(new int[]{nx,ny});
            if(nx==f[0]&&ny==f[1]){sc++;nf();}else s.removeLast();
            repaint();
        }
    }

    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        g.setColor(Color.RED); g.fillOval(f[0],f[1],T,T);
        g.setColor(Color.GREEN);
        for(int[] p:s) g.fillRect(p[0],p[1],T-1,T-1);
        g.setColor(Color.WHITE); g.drawString("Очки: "+sc,10,20);
        if(over){
            g.setFont(new Font("Arial",Font.BOLD,36));
            g.drawString("GAME OVER",W/2-120,H/2);
            g.setFont(new Font("Arial",Font.PLAIN,16));
            g.drawString("R — рестарт",W/2-50,H/2+30);
        }
    }

    public void keyPressed(KeyEvent e){
        int k=e.getKeyCode();
        if(k==KeyEvent.VK_R&&over){ reset(); repaint(); }
        if(k==KeyEvent.VK_LEFT&&dx!=T){dx=-T;dy=0;}
        if(k==KeyEvent.VK_RIGHT&&dx!=-T){dx=T;dy=0;}
        if(k==KeyEvent.VK_UP&&dy!=T){dx=0;dy=-T;}
        if(k==KeyEvent.VK_DOWN&&dy!=-T){dx=0;dy=T;}
    }
    public void keyReleased(KeyEvent e){}
    public void keyTyped(KeyEvent e){}

    public static void main(String[] a){
        JFrame f=new JFrame("Змейка");
        f.add(new S()); f.pack();
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}