package gui;


import java.awt.BorderLayout;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JWindow;

public class SplashScreen extends JWindow {
	
	private static final long serialVersionUID = 2837765466724476131L;

	public SplashScreen() {
		// Functional approach: Use Optional for resource loading
		java.util.Optional.ofNullable(getClass().getResource("/splash.jpg"))
			.map(ImageIcon::new)
			.ifPresent(icon -> getContentPane().add(new JLabel(icon), BorderLayout.CENTER));

		pack();
		setLocationRelativeTo(null);
		setVisible(true);

		// Functional approach: Use Timer with lambda instead of blocking Thread.sleep
		new javax.swing.Timer(2700, e -> {
			setVisible(false);
			dispose();
		}) {{
			setRepeats(false);
			start();
		}};
	}
} 
