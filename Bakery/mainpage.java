package Bakery;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;



public class mainpage extends JFrame implements ActionListener{
	



		JButton jb;
		JLabel bg;
		JLabel bg2;

		ImageIcon ii2;
		ImageIcon ii;

		public mainpage() {
			jb = new JButton("OPEN APP");

			ii = new ImageIcon(
					"C:\\Users\\mdimr\\eclipse-workspace\\GUI_ Project\\assects\\backery pos background (2).PNG");
			bg = new JLabel(ii);

			
			jb.setFont(new Font("Arial", Font.BOLD, 16));

			setLayout(null);
	 
			jb.setBounds(780, 500, 300, 50); 
			bg.setBounds(0, 0, 1700, 900);
//			bg2.setBounds(200, 50, 200, 200);
			add(jb);
//			add(bg2);
			add(bg);

			jb.addActionListener(this);
		}

		@Override
		public void actionPerformed(ActionEvent ae) {

			if (ae.getSource().equals(jb)) {
				new LoginFrame();
				

			}

		}

	


	public static void main(String[] args) {
		
		mainpage hp = new mainpage();
		hp.setTitle("home");
		hp.setSize(1700, 900);
		hp.setVisible(true);
		hp.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

	}

}
