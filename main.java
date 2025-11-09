import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;


import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.net.URL;
import org.json.JSONObject;

public class main {
    private static JFrame menu;
    
    private static JTextField emailInput;
    private static JPasswordField passInput;
    private static JTextField portInput;
    
    private static JLabel emailLbl;
    private static JLabel passLbl;
    private static JLabel portLbl;
    
    private static JButton loginBtn;
    private static JButton exitBtn;    
    
    private static final int margin = 20;
    private static Toolkit toolkit = Toolkit.getDefaultToolkit();
    private static Dimension screenSize = toolkit.getScreenSize();
    
    private static final String urlStr = "localhost";
    
    public static void main(String[] args) {
        setup();
        menu.setVisible(true);
    }
    
    private static boolean checkInputs(){
        String email = emailInput.getText();
        String password = passInput.getText();
        String port = portInput.getText();
        
        if(email == null || email.equals("")){
            infoBox("Please enter an email");
            return false;
        }
        
        if(!email.contains("@") || !email.contains(".") || email.contains("@.")){
            infoBox("Please enter a valid email");
            return false;
        }
        
        if(password == null || password.equals("")){
            infoBox("Please enter a password");
            return false;
        }
        
        if(password.length() < 8){
            infoBox("Password must be at least 8 characters long");
            return false;
        }
        
        if(port == null || port.equals("")){
            infoBox("Please enter a port");
            return false;
        }
        
        try{
            if(Integer.parseInt(port) < 0 || Integer.parseInt(port) > 65535){
                infoBox("Valid Ports range from 0 to 65535");
                return false;
            }   
        }catch (NumberFormatException e){
            infoBox("Please enter a valid port");
            return false;
        }
        return true;
    }
    
    private static void login(){
        String email = emailInput.getText();
        String password = passInput.getText();
        String port = portInput.getText();
        int responseCode = -1;
        
        try{
            URL url = new URL("http://" + urlStr + ":" + port + "/v1/auth/login");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            
            String jsonBody = String.format("""
                {
                    "email": "%s",
                    "password": "%s"
                }
            """, email, password);
            
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input);
            }
            
            
            // ---- Read response ----
            responseCode = connection.getResponseCode();
            System.out.println("Response Code: " + responseCode);
            
            StringBuilder response;

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line.trim());
                }
            }
            
            JSONObject jsonResponse = new JSONObject(response.toString());
            JSONObject user = jsonResponse.getJSONObject("user");
            userBox("Username: " + user.getString("username") + "\n" + 
                    "Email: " + user.getString("email") + "\n" +
                    "Role: " + user.getString("role") + "\n");

            connection.disconnect();

            
        } catch (MalformedURLException e){
            infoBox("The URL is not valid, try a diffirent URL...");
        } catch (IOException e){
            if(responseCode == -1){
                infoBox("URL: " + "http://" + urlStr + ":" + port + " is not listening, try a diffirent URL...");
            }else if (responseCode == 500){
                infoBox("Reponse Code: 500 - Internal Server Error");
            }
        }
    }
    
    private static void infoBox(String text){
        JOptionPane.showMessageDialog(
            menu, 
            text, 
            "Notice", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private static void userBox(String text){
      JOptionPane.showMessageDialog(
          menu, 
          text, 
          "Log-in Successful", 
          JOptionPane.INFORMATION_MESSAGE);
  }
    
    private static void setup(){
        intilizingComponents();
        setListeners();
    }
    
    private static void setListeners(){
        exitBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(checkInputs())
                    login();
            }
        });
    }
    
    private static void intilizingComponents(){
        menu = new JFrame();
        menu.setSize(500, 300);
        menu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menu.setLayout(null);
        menu.setLocationRelativeTo(null);
        menu.setLocation((screenSize.width/2) - (menu.getWidth()/2), (screenSize.height/2) - (menu.getHeight()/2));
        
        emailInput = new JTextField();
        emailInput.setSize(300, 40);
        emailInput.setLocation((menu.getWidth()/2) - (emailInput.getWidth()/2), margin);
        
        passInput = new JPasswordField();
        passInput.setSize(300, 40);
        passInput.setLocation((menu.getWidth()/2) - (passInput.getWidth()/2), emailInput.getY() + emailInput.getHeight() + margin);
        
        portInput = new JTextField();
        portInput.setSize(300, 40);
        portInput.setLocation((menu.getWidth()/2) - (portInput.getWidth()/2), passInput.getY() + passInput.getHeight() + margin);
        
        emailLbl = new JLabel();
        emailLbl.setText("Email:");
        emailLbl.setSize(50, 40);
        emailLbl.setLocation(emailInput.getX() - emailLbl.getWidth() - margin, emailInput.getY());
        
        passLbl = new JLabel();
        passLbl.setText("Password:");
        passLbl.setSize(70, 40);
        passLbl.setLocation(passInput.getX() - passLbl.getWidth() - margin, passInput.getY());
        
        portLbl = new JLabel();
        portLbl.setText("Port:");
        portLbl.setSize(50, 40);
        portLbl.setLocation(portInput.getX() - portLbl.getWidth() - margin, portInput.getY());
        
        exitBtn = new JButton();
        exitBtn.setText("Exit");
        exitBtn.setSize(140, 40);
        exitBtn.setLocation(portInput.getX(), portInput.getY() + portInput.getHeight() + margin);
        
        loginBtn = new JButton();
        loginBtn.setText("Login");
        loginBtn.setSize(140, 40);
        loginBtn.setLocation(portInput.getX() + loginBtn.getWidth() + margin, exitBtn.getY());
        
        menu.add(passInput);  
        menu.add(emailInput); 
        menu.add(portInput);
        menu.add(emailLbl);
        menu.add(passLbl);
        menu.add(portLbl);
        menu.add(exitBtn);
        menu.add(loginBtn);
    }
}
