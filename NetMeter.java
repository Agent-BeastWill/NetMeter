import javax.swing.*;
import java.io.*;
import java.awt.event.*;

public class NetMeter{
    static long lastRecieved=0;
    static long lastTransmitted=0;

    public static void main(String[] args){
        JFrame frame=new JFrame("NetMeter");
        frame.setSize(175,100);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        JLabel downloadLabel=new JLabel("Download: -- KB/s");
        JLabel uploadLabel=new JLabel("Upload: -- KB/s");

        JPanel panel=new JPanel();
        panel.add(downloadLabel);
        panel.add(uploadLabel);
        frame.add(panel);
        frame.setVisible(true);

        long[] first=readBytes();
        lastRecieved=first[0];
        lastTransmitted=first[1];

        Timer timer=new Timer(1000, new ActionListener(){
            public void actionPerformed(ActionEvent e){
                long[] current=readBytes();
                long recieved=current[0];
                long transmitted=current[1];

                long downloadSpeed=(recieved-lastRecieved)/1024;
                long uploadSpeed=(transmitted-lastTransmitted)/1024;

                downloadLabel.setText("Download: " + downloadSpeed + " KB/s");
                uploadLabel.setText("Upload: " + uploadSpeed + " KB/s");

                lastRecieved=recieved;
                lastTransmitted=transmitted;
            }
        });
        timer.start();
    }
    static long[] readBytes(){
        long recieved=0,transmitted=0;
        try{
            BufferedReader reader=new BufferedReader(new FileReader("/proc/net/dev"));
            String line;
            while((line=reader.readLine()) != null){
                line=line.trim();
                if(line.startsWith("wlan0:")){
                    String[] parts=line.split("\\s+");
                    recieved=Long.parseLong(parts[1]);
                    transmitted=Long.parseLong(parts[9]);
                }
            }
            reader.close();
        } catch(IOException e){
            e.printStackTrace();
        }
        return new long[]{recieved,transmitted};
    }
}
