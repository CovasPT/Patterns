package menus;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.KeyStroke;

import locale.LanguageLocale;
import observer.Observer;
import javax.swing.*;
import stock.Produto;
import stock.StockManager;

/**
 * Janela principal da aplicação de vendas, que se pretende seja capaz de
 * suportar várias línguas.
 */
public class JanelaPrincipal extends JFrame implements Observer {

	/** identificador da versão */
	private static final long serialVersionUID = 1L;

	// Campos para os componentes do menu, para acesso robusto
	private JMenu fileMenu, editMenu, managingMenu, configureMenu, helpMenu;
	private JMenuItem newItem, openItem, saveItem, saveAsItem, exitItem;
	private JMenuItem undoItem, redoItem, cutItem, copyItem, pasteItem;
	private JMenuItem outprodItem, inprodItem, newprodItem;
	private JMenuItem languageItem;
	private JMenuItem aboutItem;

	private LanguageLocale languageManager;

	/** Objeto que mantém o stock de produtos */
	StockManager stock = StockManager.getInstance();


	/** cria a janela pricipal */
	public JanelaPrincipal() {
		super();

		// Obtém a instância Singleton do gestor de idiomas e regista esta janela como um observador
		languageManager = LanguageLocale.getInstance();
		languageManager.registerObserver(this);

		setSize(800, 200);
		setLocation(100, 200);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		// Configura a UI e depois atualiza os textos para o idioma atual
		setupMenu();
		setupStock();
		updateTexts();
	}

	/** prepara o menu principal */
	private void setupMenu() {
		// criar o menu file
		fileMenu = new JMenu("File");
		newItem = createMenuItem("NEW", "new", null, this);
		openItem = createMenuItem("OPEN", "open", null, this);
		saveItem = createMenuItem("SAVE", "save", KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), this);
		saveAsItem = createMenuItem("SAVEAS", "saveas", null, this);
		exitItem = createMenuItem("EXIT", "exit", null, this);
		fileMenu.add(newItem);
		fileMenu.add(openItem);
		fileMenu.add(saveItem);
		fileMenu.add(saveAsItem);
		fileMenu.add(exitItem);

		exitItem.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JanelaPrincipal.this.dispose();
			}
		});

		// criar o menu edit
		editMenu = new JMenu("Edit");
		undoItem = createMenuItem("UNDO", "undo", KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), this);
		redoItem = createMenuItem("REDO", "redo", KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), this);
		cutItem = createMenuItem("CUT", "cut", KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK), this);
		copyItem = createMenuItem("COPY", "copy", KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK), this);
		pasteItem = createMenuItem("PASTE", "paste", KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK), this);
		editMenu.add(undoItem);
		editMenu.add(redoItem);
		editMenu.addSeparator();
		editMenu.add(cutItem);
		editMenu.add(copyItem);
		editMenu.add(pasteItem);

		// criar o menu Gestão
		managingMenu = new JMenu("Management");
		outprodItem = createMenuItem("OUTPROD", "outprod", KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK), this);
		inprodItem = createMenuItem("INPROD", "inprod", KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK), this);
		newprodItem = createMenuItem("NEWPROD", "newprod", null, this);
		managingMenu.add(outprodItem);
		managingMenu.add(inprodItem);
		managingMenu.addSeparator();
		managingMenu.add(newprodItem);

		// criar o menu configurar
		configureMenu = new JMenu("Configure");
		languageItem = createMenuItem("LANGUAGE", "language", null, this);
		configureMenu.add(languageItem);

		// criar o menu help
		helpMenu = new JMenu("Help");
		aboutItem = createMenuItem("ABOUT", "about", null, this);
		helpMenu.add(aboutItem);

		// criar o menu principal
		JMenuBar mainMenu = new JMenuBar();
		mainMenu.add(fileMenu);
		mainMenu.add(editMenu);
		mainMenu.add(managingMenu);
		mainMenu.add(configureMenu);
		mainMenu.add(helpMenu);

		setJMenuBar(mainMenu);
	}

	/** método que ajuda a criar menu items */
	private JMenuItem createMenuItem(String text, String action, KeyStroke key, ActionListener list) {
		// O texto será definido em updateTexts(), aqui usamos a chave como placeholder inicial
		JMenuItem menu = new JMenuItem(text);
		menu.setActionCommand(action);
		menu.addActionListener(list);
		if (key != null)
			menu.setAccelerator(key);
		return menu;
	}

	/** método que cria os produtos e o stock */
	private void setupStock() {
		Produto pe = new Produto(1, "Produto exemplo", 30, 10);
		stock.addProduto(pe, 50);
		Produto mo = new Produto(2, "Mão de Obra", 30, 10);
		stock.addProduto(mo, -1);

		Produto p1 = new Produto(3, "Peça simples 1", 20, 17);
		stock.addProduto(p1, 20);
		Produto p2 = new Produto(4, "Peça simples 2", 20, 18);
		stock.addProduto(p2, 15);

		Produto p3 = new Produto(5, "teste", 39, 33);
		stock.addProduto(p3, 80);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * java.awt.event.ActionListener#actionPerformed(java.awt.event.ActionEvent)
	 */
	public void actionPerformed(ActionEvent e) {
		// processar os eventos aqui...
		String cmd = e.getActionCommand();
		if (cmd.equals("language")) {
			LanguageDialog langD = new LanguageDialog(this);
			langD.setVisible(true);
		} else if (cmd.equals("inprod")) {
			MenuES menuES = new MenuES(this, languageManager.get("INMENU_TITLE"), stock, 1);
			menuES.setVisible(true);
		} else if (cmd.equals("outprod")) {
			MenuES menuES = new MenuES(this, languageManager.get("OUTMENU_TITLE"), stock, -1);
			menuES.setVisible(true);
		} else if (cmd.equals("newprod")) {
			MenuNovoProduto menuNew = new MenuNovoProduto(this, stock);
			menuNew.setVisible(true);
		}
	}

	/**
	 * Este método é chamado pelo Subject (LanguageLocale) quando o idioma muda.
	 */
	@Override
	public void update() {
		updateTexts();
	}

	/**
	 * Atualiza todos os textos da interface gráfica para o idioma selecionado.
	 */
	private void updateTexts() {
		setTitle(languageManager.get("TITLE"));

		// Atualiza os menus principais
		fileMenu.setText(languageManager.get("FILE"));
		editMenu.setText(languageManager.get("EDIT"));
		managingMenu.setText(languageManager.get("MANAGING"));
		configureMenu.setText(languageManager.get("CONFIGURE"));
		helpMenu.setText(languageManager.get("HELP"));

		// Atualiza os itens do menu "File"
		newItem.setText(languageManager.get("NEW"));
		openItem.setText(languageManager.get("OPEN"));
		saveItem.setText(languageManager.get("SAVE"));
		saveAsItem.setText(languageManager.get("SAVEAS"));
		exitItem.setText(languageManager.get("EXIT"));

		// Atualiza os itens do menu "Edit"
		undoItem.setText(languageManager.get("UNDO"));
		redoItem.setText(languageManager.get("REDO"));
		cutItem.setText(languageManager.get("CUT"));
		copyItem.setText(languageManager.get("COPY"));
		pasteItem.setText(languageManager.get("PASTE"));

		// Atualiza os itens do menu "Managing"
		outprodItem.setText(languageManager.get("OUTPROD"));
		inprodItem.setText(languageManager.get("INPROD"));
		newprodItem.setText(languageManager.get("NEWPROD"));

		// Atualiza os itens do menu "Configure"
		languageItem.setText(languageManager.get("LANGUAGE"));

		// Atualiza os itens do menu "Help"
		aboutItem.setText(languageManager.get("ABOUT"));
	}

	public static void main(String[] args) {
		// Garante que a UI é criada e atualizada na Event Dispatch Thread (EDT)
		SwingUtilities.invokeLater(() -> {
			JanelaPrincipal jan = new JanelaPrincipal();
			jan.setVisible(true);
		});
	}

}
