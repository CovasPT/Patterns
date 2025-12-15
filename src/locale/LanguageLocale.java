package locale;
import observer.Observer;
import observer.Subject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import java.io.*;
import java.util.*;

/**
 * Esta classe tem por objectivo fornecer os nomes dos comandos e demais texto
 * presente nos controlos de uma aplicação. Cada texto está identificado por uma
 * chave. Assim na criação da aplicação basta dar a chave que esta classe
 * encarrega-se de lhe atribuir o texto correcto na linguagem correcta.
 * 
 * @author F. Sérgio (da parte inicial, restante deve ser feita pelos alunos)
 *
 */
public class LanguageLocale implements Subject{

	private List<Observer> observers;
	private ResourceBundle msg;
	private Locale currentLocale;
	private String language; // linguagem actual
	private HashMap<String, String> words = new HashMap<String, String>(); // Mapa com as relaçõess entre chaves e texto
	private static LanguageBrowser langBrowser = new LanguageBrowser(); // classe que carrega as várias linguagens

	private static LanguageLocale instance;

	private LanguageLocale() {
		observers = new ArrayList<>();
		String langFileName = "portugues.lang"; // Usado como fallback

		// ler o ficheiro de configuração da linguagem
		try (BufferedReader br = new BufferedReader(new FileReader("linguagens/defaultlang.cfg"))) {
			String readLine = br.readLine();
			if (readLine != null && !readLine.trim().isEmpty()) {
				langFileName = readLine.trim();
			}
		} catch (IOException e) {
			System.err.println("Aviso: Ficheiro 'defaultlang.cfg' não encontrado. Usando fallback: " + langFileName);
		}

		// Carrega a linguagem inicial. Não notifica porque nenhum observador está registado ainda.
		loadLanguageFromFile(langFileName);
	}


		public static LanguageLocale getInstance() {
			if (instance == null) instance = new LanguageLocale();			
			return instance;
		}

		public void setLocale(Locale locale) {
			// Este método parece pertencer a uma abordagem diferente (ResourceBundle)
			// e não está a ser usado pelo resto da aplicação.
			this.currentLocale = locale;
			this.msg = ResourceBundle.getBundle(currentLocale.toString(), currentLocale);
			notifyObservers();
		}

		// Typo: deveria ser getString
		public String geString(String key) {
			return msg.getString(key);
		}

		public void registerObserver(Observer o) {
			observers.add(o);
		}

		public void removeObserver(Observer o) {
			observers.remove(o);
		}

		public void notifyObservers() {
			for (Observer o : observers) {
				o.update();
			}
		}

	/**
	 * Altera a linguagem dinamicamente, recarrega as traduções e notifica os observadores.
	 *
	 * @param langFilename O nome do ficheiro .lang a ser carregado.
	 */
	public void changeLanguage(String langFilename) {
		loadLanguageFromFile(langFilename);
		// Notificar todos os observadores que a linguagem mudou
		notifyObservers();
	}

	/**
	 * Carrega as traduções de um ficheiro de linguagem para o mapa 'words'.
	 * @param langFilename O nome do ficheiro .lang a ser carregado.
	 */
	private void loadLanguageFromFile(String langFilename) {
		words.clear();
		try (BufferedReader br = new BufferedReader(new FileReader(new File("linguagens/" + langFilename)))) {
			// ler a descrição da linguagem
			String langName = br.readLine();
			if (langName == null || langName.trim().isEmpty()) {
				// Fallback para o nome do ficheiro se a primeira linha estiver vazia/ausente, para evitar nulos.
				this.language = new File(langFilename).getName();
			} else {
				this.language = langName.trim();
			}
			while (true) {
				String s = br.readLine();
				if (s == null) // não tem linha? termina a leitura
					break;
				if (s.equals("")) // linha vazia? continua para a linha seguinte
					continue;
				if (s.charAt(0) == '#') // é uma linha de comentário logo passa à próxima linha
					continue;
				String strs[] = s.split("=");
				// não tem duas string? dá erro... Ignora esta entrada e passa à pròxima
				if (strs.length != 2)
					continue;
				// se tem duas strings a primeira é a chave e a segunda o texto
				words.put(strs[0].trim(), strs[1].trim());
			}
		} catch (IOException e) {
			System.err.println("Erro na leitura do ficheiro de linguagem " + langFilename);
			e.printStackTrace();
			// Em caso de erro, o mapa 'words' estará vazio, o que fará com que get() retorne "???"
		}
	}


	/**
	 * retorna o texto relacionado com um dado código
	 * 
	 * @param key o código do texto
	 * @return o texto a colocar na aplicação
	 */
	public String get(String key) {
		String val = words.get(key);
		return val == null ? "???" : val;
	}

	/**
	 * método que retorna os nomes das linguagens suportadas pela aplicação
	 * 
	 * @return um array com os nomes da linguagens suportadas
	 */
	public static String[] getLanguages() {
		return langBrowser.getLinguagens();
	}

	/**
	 * Retorna os nomes dos ficheiros onde estão definidas as linguagens
	 * 
	 * @return um array com os nomes dos ficheiros onde estão definidas as
	 *         linguagens
	 */
	public static String[] getFilenames() {
		return langBrowser.getFilenames();
	}

	/**
	 * Retorna o índice da linguagem seleccionada dentro das linguagens que estão
	 * definidas.
	 * O índice deve ser visto no retorno do método getLanguages()
	 * 
	 * @return o índice da linguagem seleccionada
	 */
	public int getSelectedLanguageIndex() {
		String[] availableLang = getLanguages();
		for (int i = 0; i < availableLang.length; i++)
			if (availableLang[i].equals(language))
				return i;

		return -1;
	}

	/**
	 * Retorna o nome da linguagem que está a ser usada
	 * 
	 * @return o nome da linguagem que está a ser usada
	 */
	public String getSelectedLanguage() {
		return language;
	}

	/**
	 * Método que define qual a nova linguagem por defeito
	 * Ou seja, qual a linguagem que deve ser carregada quando a aplicação começa
	 * Vai gravar o nome dessa linguagem no ficheiro "defaultlang.cfg"
	 * 
	 * @param lang o nome da nova linguagem por defeito
	 */
	public static void setDefaultLanguage(String lang) {

		// Verificação defensiva para prevenir NullPointerException se um nome de idioma nulo for passado.
		if (lang == null) {
			return;
		}

		// Get the filename
		String[] availableLang = getLanguages();
		String[] availableFiles = getFilenames();

		String strFilename = null;

		for (int i = 0; i < availableLang.length; i++) {
			if (lang.compareToIgnoreCase(availableLang[i]) == 0) {
				strFilename = availableFiles[i];
			}
		}

		if (strFilename != null) {
			try {
				File fileDefLang = new File("linguagens/defaultlang.cfg");
				// Garante que a pasta pai existe antes de tentar escrever o ficheiro
				fileDefLang.getParentFile().mkdirs();
				BufferedWriter bw = new BufferedWriter(new PrintWriter(fileDefLang));
				bw.write(strFilename);
				bw.close();
			} catch (IOException e) {
				System.err.println("Erro ao gravar o ficheiro de configuração de linguagem por defeito.");
				e.printStackTrace();
			}
		}
	}

	/**
	 * clase privada que vai verificar quantos ficheiros de linguagens estão
	 * definidos
	 * É static para poder ser acedida mesmo antes de se ter o objecto de Linguagem
	 * 
	 * @author F. Sérgio Barbosa
	 */
	private static class LanguageBrowser {

		String[] asLinguagens; // lista das linguagens
		String[] fileNames; // lista dos ficheiros com linguagens

		public LanguageBrowser() {

			File linguagensDir = new File("linguagens");
			File[] files = null;

			// Procura ficheiros .lang, mas de forma segura
			if (linguagensDir.exists() && linguagensDir.isDirectory()) {
				files = linguagensDir.listFiles(
						(dir, name) -> name.toLowerCase().endsWith(".lang")
				);
			}

			// Se o diretório não existir ou estiver vazio, inicializa com um array vazio para evitar NullPointerException
			if (files == null) {
				files = new File[0];
			}
			
			// vai ver para cada ficheiro qual a linguagem que suporta
			// essa informação está logo na primeira linha
			try {
				asLinguagens = new String[files.length];
				fileNames = new String[files.length];
				for (int i = 0; i < files.length; i++) {
					// ler o ficheiro da linguagem para ver a linguagem
					try (BufferedReader br = new BufferedReader(new FileReader(files[i]))) {
						String langName = br.readLine();
						// Se o ficheiro estiver vazio ou a primeira linha for em branco, use o nome do ficheiro como fallback.
						if (langName == null || langName.trim().isEmpty()) {
							asLinguagens[i] = files[i].getName();
						} else {
							asLinguagens[i] = langName.trim();
						}
						fileNames[i] = files[i].getName();
					}
					System.out.println(asLinguagens[i]);
				}
			} catch (Exception e) {
				System.err.println("Ocorreu um erro ao ler os ficheiros de linguagem.");
				e.printStackTrace();
				// Fallback seguro para um estado vazio
				asLinguagens = new String[0];
				fileNames = new String[0];
			}
		}

		public String[] getLinguagens() {
			return asLinguagens;
		}

		public String[] getFilenames() {
			return fileNames;
		}
	}
}
