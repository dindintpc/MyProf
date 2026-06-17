package view;

import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Color;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;
import javax.swing.JFrame;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.JSeparator;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.BorderFactory;
import javax.swing.JTabbedPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class PlanejamentoSemanal {

	private JFrame frame;
	private static boolean loginSucesso = false; 
	
	// Banco de dados em memória
	private static ArrayList<String> listaUsuarios = new ArrayList<>();
	private static ArrayList<String> listaSenhas = new ArrayList<>();

	// Componentes das abas
	private JTabbedPane tabbedPane;
	private JPanel abaAlunos;
	private JPanel abaAgenda;
	private JPanel abaPagamentos;

	// Modelos de tabelas
	private DefaultTableModel modeloTabelaAlunos;
	private DefaultTableModel modeloTabelaPagamentos;
	private JTable tabelaAlunos;
	private JTable tabelaPagamentos;

	// Componentes da Agenda
	private ArrayList<JLabel> listaLabelsDias = new ArrayList<>();
	private JTextField[][] gridCamposTexto;
	private JButton[][] gridBotoesAdicionar;

	// Padrão Visual Moderno
	private final Color COR_PRINCIPAL = new Color(219, 112, 147); 
	private final Color COR_DESTAQUE = new Color(70, 130, 180);
	private final Color COR_TEXTO_ESCURO = new Color(45, 45, 45);
	private final Font FONTE_PADRAO = new Font("Segoe UI", Font.PLAIN, 13);
	private final Font FONTE_NEGRITO = new Font("Segoe UI", Font.BOLD, 13);

	public static void main(String[] args) {
		listaUsuarios.add("admin");
		listaSenhas.add("1234");
		listaUsuarios.add("professor");
		listaSenhas.add("5678");

		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					realizarLoginAdmin();
					if (loginSucesso) {
						PlanejamentoSemanal window = new PlanejamentoSemanal();
						window.frame.setVisible(true);
					} else {
						System.exit(0); 
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	private static void realizarLoginAdmin() {
		final JDialog dialogLogin = new JDialog((JFrame)null, "Controle de Acesso", true);
		dialogLogin.setSize(400, 260);
		dialogLogin.setLocationRelativeTo(null); 
		dialogLogin.getContentPane().setLayout(null);
		dialogLogin.getContentPane().setBackground(Color.WHITE);

		JLabel lblTxt = new JLabel("Login do Sistema");
		lblTxt.setFont(new Font("Segoe UI", Font.BOLD, 18));
		lblTxt.setBounds(20, 15, 340, 30);
		dialogLogin.getContentPane().add(lblTxt);

		JLabel lblUser = new JLabel("Usuário:");
		lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lblUser.setBounds(20, 60, 60, 25);
		dialogLogin.getContentPane().add(lblUser);

		final JTextField txtUser = new JTextField();
		txtUser.setBounds(90, 60, 260, 25);
		dialogLogin.getContentPane().add(txtUser);

		JLabel lblPass = new JLabel("Senha:");
		lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lblPass.setBounds(20, 100, 60, 25);
		dialogLogin.getContentPane().add(lblPass);

		final JPasswordField txtPass = new JPasswordField();
		txtPass.setBounds(90, 100, 260, 25);
		dialogLogin.getContentPane().add(txtPass);

		JButton btnEntrar = new JButton("Entrar");
		btnEntrar.setBounds(90, 145, 120, 30);
		btnEntrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnEntrar.setFocusable(false);
		btnEntrar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String usuarioDigitado = txtUser.getText().trim();
				String senhaDigitada = new String(txtPass.getPassword()).trim();

				boolean encontrado = false;
				for (int i = 0; i < listaUsuarios.size(); i++) {
					if (listaUsuarios.get(i).equals(usuarioDigitado) && listaSenhas.get(i).equals(senhaDigitada)) {
						encontrado = true;
						break;
					}
				}

				if (encontrado) {
					loginSucesso = true;
					dialogLogin.dispose(); 
				} else {
					JOptionPane.showMessageDialog(dialogLogin, "Usuário ou Senha inválidos!", "Erro", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
		dialogLogin.getContentPane().add(btnEntrar);

		JButton btnCancelar = new JButton("Cancelar");
		btnCancelar.setBounds(230, 145, 120, 30);
		btnCancelar.setFocusable(false);
		btnCancelar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				loginSucesso = false;
				dialogLogin.dispose();
			}
		});
		dialogLogin.getContentPane().add(btnCancelar);

		JButton btnGerenciarContas = new JButton("Cadastrar ou Mudar Senha");
		btnGerenciarContas.setFont(new Font("Segoe UI", Font.BOLD, 11));
		btnGerenciarContas.setBounds(90, 185, 260, 25);
		btnGerenciarContas.setFocusable(false);
		btnGerenciarContas.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				abrirJanelaGerenciarUsuarios(dialogLogin);
			}
		});
		dialogLogin.getContentPane().add(btnGerenciarContas);

		dialogLogin.setVisible(true);
	}

	private static void abrirJanelaGerenciarUsuarios(JDialog pai) {
		final JDialog dialogGerenciar = new JDialog(pai, "Gerenciador de Usuários", true);
		dialogGerenciar.setSize(380, 250);
		dialogGerenciar.setLocationRelativeTo(pai);
		dialogGerenciar.getContentPane().setLayout(null);
		dialogGerenciar.getContentPane().setBackground(Color.WHITE);

		JLabel lblInfo = new JLabel("Digite o usuário desejado:");
		lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lblInfo.setBounds(20, 15, 320, 25);
		dialogGerenciar.getContentPane().add(lblInfo);

		JLabel lblUser = new JLabel("Usuário:");
		lblUser.setBounds(20, 55, 100, 25);
		dialogGerenciar.getContentPane().add(lblUser);

		final JTextField txtNovoUser = new JTextField();
		txtNovoUser.setBounds(130, 55, 200, 25);
		dialogGerenciar.getContentPane().add(txtNovoUser);

		JLabel lblPass = new JLabel("Senha Nova:");
		lblPass.setBounds(20, 95, 100, 25);
		dialogGerenciar.getContentPane().add(lblPass);

		final JPasswordField txtNovaPass = new JPasswordField();
		txtNovaPass.setBounds(130, 95, 200, 25);
		dialogGerenciar.getContentPane().add(txtNovaPass);

		JButton btnGravar = new JButton("Salvar / Alterar");
		btnGravar.setBounds(40, 145, 140, 30);
		btnGravar.setFocusable(false);
		btnGravar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String user = txtNovoUser.getText().trim();
				String senha = new String(txtNovaPass.getPassword()).trim();

				if (user.isEmpty() || senha.isEmpty()) {
					JOptionPane.showMessageDialog(dialogGerenciar, "Preencha ambos os campos!", "Aviso", JOptionPane.WARNING_MESSAGE);
					return;
				}

				int indexExistente = listaUsuarios.indexOf(user);
				if (indexExistente != -1) {
					listaSenhas.set(indexExistente, senha);
					JOptionPane.showMessageDialog(dialogGerenciar, "Senha do usuário '" + user + "' alterada com sucesso!", "Atualizado", JOptionPane.INFORMATION_MESSAGE);
				} else {
					listaUsuarios.add(user);
					listaSenhas.add(senha);
					JOptionPane.showMessageDialog(dialogGerenciar, "Novo usuário '" + user + "' cadastrado com sucesso!", "Registrado", JOptionPane.INFORMATION_MESSAGE);
				}
				dialogGerenciar.dispose();
			}
		});
		dialogGerenciar.getContentPane().add(btnGravar);

		JButton btnVoltar = new JButton("Voltar");
		btnVoltar.setBounds(200, 145, 130, 30);
		btnVoltar.setFocusable(false);
		btnVoltar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				dialogGerenciar.dispose();
			}
		});
		dialogGerenciar.getContentPane().add(btnVoltar);

		dialogGerenciar.setVisible(true);
	}

	public PlanejamentoSemanal() {
		initialize();
	}

	private void initialize() {
		frame = new JFrame();
		frame.setTitle("SGE - Sistema Escolar Prático (Modo Admin)");
		frame.setBounds(100, 50, 1000, 880); 
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(new BorderLayout());

		JPanel barraSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
		barraSuperior.setBackground(new Color(248, 249, 250));
		barraSuperior.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

		JButton btnFloatingCadastro = new JButton("Matricular Novo Aluno");
		btnFloatingCadastro.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnFloatingCadastro.setForeground(Color.WHITE);
		btnFloatingCadastro.setBackground(COR_DESTAQUE);
		btnFloatingCadastro.setFocusable(false);
		btnFloatingCadastro.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				abrirFormularioFlutuanteAluno();
			}
		});
		barraSuperior.add(btnFloatingCadastro);
		frame.getContentPane().add(barraSuperior, BorderLayout.NORTH);

		tabbedPane = new JTabbedPane();
		tabbedPane.setFont(FONTE_NEGRITO);
		frame.getContentPane().add(tabbedPane, BorderLayout.CENTER);

		abaAlunos = new JPanel();
		abaAgenda = new JPanel();
		abaPagamentos = new JPanel();

		tabbedPane.addTab("Alunos Matriculados", abaAlunos);
		tabbedPane.addTab("Agenda Semanal", abaAgenda);
		tabbedPane.addTab("Painel Financeiro", abaPagamentos);

		configurarAbaAlunos();
		configurarAbaAgenda();
		configurarAbaPagamentos();
	}

	/**
	 * ABA 1: Listagem Geral de Alunos
	 */
	private void configurarAbaAlunos() {
		abaAlunos.setLayout(new BorderLayout());
		abaAlunos.setBackground(Color.WHITE);

		JLabel lblTituloAlunos = new JLabel("Lista de Alunos Matriculados", SwingConstants.CENTER);
		lblTituloAlunos.setFont(new Font("Segoe UI", Font.BOLD, 22));
		lblTituloAlunos.setForeground(COR_PRINCIPAL);
		lblTituloAlunos.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
		abaAlunos.add(lblTituloAlunos, BorderLayout.NORTH);

		String[] colunas = {"ID", "Nome do Aluno", "Telefone de Contato", "Responsável"};
		modeloTabelaAlunos = new DefaultTableModel(colunas, 0) {
			@Override
			public boolean isCellEditable(int row, int column) { return false; }
		};
		tabelaAlunos = new JTable(modeloTabelaAlunos);
		tabelaAlunos.setFont(FONTE_PADRAO);
		tabelaAlunos.setRowHeight(30);
		tabelaAlunos.getTableHeader().setFont(FONTE_NEGRITO);

		modeloTabelaAlunos.addRow(new Object[]{"1", "ANA JULIA", "(34) 99999-1111", "Cláudia"});
		modeloTabelaAlunos.addRow(new Object[]{"2", "LUIS", "(34) 99999-2222", "Marcos"});
		modeloTabelaAlunos.addRow(new Object[]{"3", "HEITOR", "(34) 99999-3333", "Patrícia"});
		modeloTabelaAlunos.addRow(new Object[]{"4", "EMANUELY", "(34) 99999-4444", "Letícia"});

		JScrollPane scrollTabela = new JScrollPane(tabelaAlunos);
		abaAlunos.add(scrollTabela, BorderLayout.CENTER);

		JPanel painelAcoesAlunos = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
		painelAcoesAlunos.setBackground(Color.GRAY);
		
		JButton btnRemoverAluno = new JButton("Remover Aluno Selecionado");
		btnRemoverAluno.setFont(FONTE_NEGRITO);
		btnRemoverAluno.setFocusable(false);
		btnRemoverAluno.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int linhaSelecionada = tabelaAlunos.getSelectedRow();
				if(linhaSelecionada >= 0) {
					String nomeAluno = (String) modeloTabelaAlunos.getValueAt(linhaSelecionada, 1);
					int resposta = JOptionPane.showConfirmDialog(frame, "Deseja realmente remover " + nomeAluno + "?", "Confirmação", JOptionPane.YES_NO_OPTION);
					if(resposta == JOptionPane.YES_OPTION) {
						modeloTabelaAlunos.removeRow(linhaSelecionada);
						for(int i = modeloTabelaPagamentos.getRowCount() - 1; i >= 0; i--) {
							if(modeloTabelaPagamentos.getValueAt(i, 0).equals(nomeAluno)) {
								modeloTabelaPagamentos.removeRow(i);
							}
						}
					}
				} else {
					JOptionPane.showMessageDialog(frame, "Selecione um aluno na tabela para remover.", "Aviso", JOptionPane.WARNING_MESSAGE);
				}
			}
		});
		painelAcoesAlunos.add(btnRemoverAluno);
		abaAlunos.add(painelAcoesAlunos, BorderLayout.SOUTH);
	}

	/**
	 * JANELA FLUTUANTE: Cadastro Prático de Alunos
	 */
	private void abrirFormularioFlutuanteAluno() {
		final JDialog dialogForm = new JDialog(frame, "Matrícula Instantânea", true);
		dialogForm.setSize(460, 360); 
		dialogForm.setLocationRelativeTo(frame);
		dialogForm.getContentPane().setLayout(null);
		dialogForm.getContentPane().setBackground(Color.WHITE);

		JLabel lblForm = new JLabel("Novo Aluno");
		lblForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
		lblForm.setForeground(COR_DESTAQUE);
		lblForm.setBounds(25, 15, 400, 25);
		dialogForm.getContentPane().add(lblForm);

		JLabel lblNome = new JLabel("Nome do Aluno *");
		lblNome.setFont(FONTE_NEGRITO);
		lblNome.setBounds(25, 60, 150, 20);
		dialogForm.getContentPane().add(lblNome);

		final JTextField txtNovoNome = new JTextField();
		txtNovoNome.setBounds(160, 58, 250, 26);
		txtNovoNome.setFont(FONTE_PADRAO);
		dialogForm.getContentPane().add(txtNovoNome);

		JLabel lblFone = new JLabel("Celular / Wpp *");
		lblFone.setFont(FONTE_NEGRITO);
		lblFone.setBounds(25, 105, 150, 20);
		dialogForm.getContentPane().add(lblFone);

		final JTextField txtNovoFone = new JTextField();
		txtNovoFone.setBounds(160, 103, 250, 26);
		txtNovoFone.setFont(FONTE_PADRAO);
		dialogForm.getContentPane().add(txtNovoFone);

		JLabel lblResp = new JLabel("Responsável Legal");
		lblResp.setFont(FONTE_NEGRITO);
		lblResp.setBounds(25, 150, 150, 20);
		dialogForm.getContentPane().add(lblResp);

		final JTextField txtNovoResp = new JTextField();
		txtNovoResp.setBounds(160, 148, 250, 26);
		txtNovoResp.setFont(FONTE_PADRAO);
		dialogForm.getContentPane().add(txtNovoResp);

		JLabel lblValor = new JLabel("Mensalidade (R$) *");
		lblValor.setFont(FONTE_NEGRITO);
		lblValor.setBounds(25, 195, 150, 20);
		dialogForm.getContentPane().add(lblValor);

		final JTextField txtNovoValor = new JTextField("250,00"); 
		txtNovoValor.setBounds(160, 193, 250, 26);
		txtNovoValor.setFont(FONTE_PADRAO);
		dialogForm.getContentPane().add(txtNovoValor);

		JButton btnSalvar = new JButton("Concluir Matrícula");
		btnSalvar.setFont(FONTE_NEGRITO);
		btnSalvar.setBounds(160, 250, 250, 35); 
		btnSalvar.setFocusable(false);
		
		btnSalvar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String nome = txtNovoNome.getText().trim().toUpperCase();
				String fone = txtNovoFone.getText().trim();
				String resp = txtNovoResp.getText().trim();
				String valor = txtNovoValor.getText().trim();

				if(nome.isEmpty() || fone.isEmpty()) {
					JOptionPane.showMessageDialog(dialogForm, "Nome e Telefone são obrigatórios!", "Aviso", JOptionPane.WARNING_MESSAGE);
					return;
				}

				if(valor.isEmpty()) {
					valor = "250,00"; 
				}

				if(!valor.toUpperCase().contains("R$")) {
					valor = "R$ " + valor;
				}

				for(int i = 0; i < modeloTabelaAlunos.getRowCount(); i++) {
					if(modeloTabelaAlunos.getValueAt(i, 1).toString().equals(nome)) {
						JOptionPane.showMessageDialog(dialogForm, "Aluno já cadastrado!", "Erro", JOptionPane.ERROR_MESSAGE);
						return;
					}
				}

				int proximoID = modeloTabelaAlunos.getRowCount() + 1;
				modeloTabelaAlunos.addRow(new Object[]{String.valueOf(proximoID), nome, fone, resp.isEmpty() ? "-" : resp});
				
				modeloTabelaPagamentos.addRow(new Object[]{nome, "Junho", valor, "---", "10/06/2026", "PENDENTE"});

				JOptionPane.showMessageDialog(frame, "Matrícula efetuada com sucesso!");
				dialogForm.dispose();
			}
		});
		dialogForm.getContentPane().add(btnSalvar);
		dialogForm.setVisible(true);
	}

	/**
	 * ABA 2: Grid Prático da Agenda (ATUALIZADO COM FLUXO DE EDIÇÃO E EXCLUSÃO)
	 */
	private void configurarAbaAgenda() {
		abaAgenda.setLayout(null);
		abaAgenda.setBackground(Color.WHITE);

		final Color corAnaJulia = new Color(255, 182, 193); 
		final Color corLuis     = new Color(255, 255, 153); 
		final Color corHeitor   = new Color(173, 216, 230); 
		final Color corEmanuely = new Color(204, 255, 153); 
		final Color corMisto    = new Color(230, 230, 250); 
		final Color corVazio    = new Color(245, 245, 245); 
		Color corDestaqueDias = new Color(255, 140, 155);

		final JLabel lblTitulo = new JLabel("Planejamento Semanal de Aulas");
		lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
		lblTitulo.setForeground(COR_PRINCIPAL); 
		lblTitulo.setBounds(10, 11, 850, 40);
		abaAgenda.add(lblTitulo);

		final String[] dias = {"Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira", "Sexta-feira"};
		final int colunaInicialX = 140;
		int larguraColunaPadrao = 130; 
		
		for (int i = 0; i < dias.length; i++) {
			JLabel lblDia = new JLabel(dias[i]);
			lblDia.setHorizontalAlignment(SwingConstants.CENTER);
			lblDia.setFont(new Font("Segoe UI", Font.BOLD, 13));
			lblDia.setOpaque(true);                        
			lblDia.setBackground(corDestaqueDias);         
			lblDia.setForeground(Color.WHITE);             
			lblDia.setBounds(colunaInicialX + (i * larguraColunaPadrao) + 5, 70, larguraColunaPadrao - 8, 30);
			abaAgenda.add(lblDia);
			listaLabelsDias.add(lblDia);
		}

		final String[] horarios = {"7h", "8h", "9h", "10h", "11h", "12h", "13h", "14h", "15h", "16h", "17h", "18h", "19h"};
		final int AppY = 110;
		final int alturaLinha = 40; 

		gridCamposTexto = new JTextField[horarios.length][dias.length];
		gridBotoesAdicionar = new JButton[horarios.length][dias.length];

		for (int h = 0; h < horarios.length; h++) {
			JTextField txtHorario = new JTextField(horarios[h]);
			txtHorario.setFont(new Font("Segoe UI", Font.BOLD, 13));
			txtHorario.setForeground(new Color(180, 40, 40)); 
			txtHorario.setHorizontalAlignment(SwingConstants.CENTER);
			txtHorario.setBackground(Color.WHITE); 
			txtHorario.setEditable(false);
			txtHorario.setBounds(40, AppY + (h * alturaLinha), 70, 30); 
			abaAgenda.add(txtHorario);

			for (int d = 0; d < dias.length; d++) {
				final JTextField txtAgendamento = new JTextField();
				txtAgendamento.setBounds(colunaInicialX + (d * larguraColunaPadrao) + 5, AppY + (h * alturaLinha), larguraColunaPadrao - 42, 30);
				txtAgendamento.setFont(new Font("Segoe UI", Font.BOLD, 11)); 
				txtAgendamento.setHorizontalAlignment(SwingConstants.CENTER);
				txtAgendamento.setText("-"); 
				txtAgendamento.setBackground(corVazio);
				txtAgendamento.setForeground(Color.GRAY); 
				txtAgendamento.setEditable(false);

				abaAgenda.add(txtAgendamento);
				gridCamposTexto[h][d] = txtAgendamento;

				JButton btnAdicionar = new JButton("+");
				btnAdicionar.setFont(new Font("Segoe UI", Font.BOLD, 11));
				btnAdicionar.setBounds(colunaInicialX + (d * larguraColunaPadrao) + larguraColunaPadrao - 35, AppY + (h * alturaLinha), 32, 30);
				btnAdicionar.setFocusable(false);
				
				btnAdicionar.addActionListener(new ActionListener() {
					@Override
					public void actionPerformed(ActionEvent e) {
						int totalAlunos = modeloTabelaAlunos.getRowCount();
						if (totalAlunos == 0) {
							JOptionPane.showMessageDialog(frame, "Nenhum aluno no sistema!", "Aviso", JOptionPane.WARNING_MESSAGE);
							return;
						}

						String textoAtual = txtAgendamento.getText().trim();
						String acaoSelecionada = "Adicionar";

						// SE JÁ HOUVER AGENDAMENTO: Pergunta se deseja adicionar mais um, substituir tudo ou limpar o horário.
						if (!textoAtual.equals("-") && !textoAtual.isEmpty()) {
							String[] opcoesAcao = {"Adicionar Aluno (Grupo)", "Substituir Aluno", "Limpar / Desmarcar Horário", "Cancelar"};
							int respostaAcao = JOptionPane.showOptionDialog(frame, 
									"Este horário já está ocupado por: " + textoAtual + "\nO que deseja fazer?", 
									"Gerenciar Horário", 
									JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoesAcao, opcoesAcao[0]);
							
							if (respostaAcao == 1) { // Substituir
								acaoSelecionada = "Substituir";
							} else if (respostaAcao == 2) { // Limpar / Excluir
								txtAgendamento.setText("-");
								txtAgendamento.setBackground(corVazio);
								txtAgendamento.setForeground(Color.GRAY);
								return;
							} else if (respostaAcao == 3 || respostaAcao == JOptionPane.CLOSED_OPTION) { // Cancelar
								return;
							}
						}

						// Monta a lista de seleção de alunos
						String[] opcoesAlunos = new String[totalAlunos + 1];
						opcoesAlunos[0] = "-- SELECIONE --";
						for (int i = 0; i < totalAlunos; i++) {
							opcoesAlunos[i + 1] = (String) modeloTabelaAlunos.getValueAt(i, 1);
						}

						String escolhaAluno = (String) JOptionPane.showInputDialog(frame, "Selecione o aluno para o horário:", "Agendar", JOptionPane.QUESTION_MESSAGE, null, opcoesAlunos, opcoesAlunos[0]);
						
						if (escolhaAluno != null && !escolhaAluno.equals(opcoesAlunos[0])) {
							txtAgendamento.setForeground(COR_TEXTO_ESCURO);
							
							if (acaoSelecionada.equals("Substituir") || textoAtual.equals("-") || textoAtual.isEmpty()) {
								// Define o novo valor de forma limpa (muda/substitui)
								txtAgendamento.setText(escolhaAluno);
								
								if (escolhaAluno.contains("ANA JULIA")) txtAgendamento.setBackground(corAnaJulia);
								else if (escolhaAluno.contains("LUIS"))     txtAgendamento.setBackground(corLuis);
								else if (escolhaAluno.contains("HEITOR"))   txtAgendamento.setBackground(corHeitor);
								else if (escolhaAluno.contains("EMANUELY")) txtAgendamento.setBackground(corEmanuely);
								else txtAgendamento.setBackground(Color.WHITE);
							} else {
								// Concatena no mesmo horário (Adiciona em grupo)
								txtAgendamento.setText(textoAtual + " / " + escolhaAluno);
								txtAgendamento.setBackground(corMisto);
							}
						}
					}
				});
				abaAgenda.add(btnAdicionar);
				gridBotoesAdicionar[h][d] = btnAdicionar;
			}
		}

		final JSeparator separator = new JSeparator();
		separator.setBounds(50, 640, 750, 2);
		abaAgenda.add(separator);

		JLabel lblObservacao = new JLabel("Observações");
		lblObservacao.setFont(new Font("Segoe UI", Font.BOLD, 15));
		lblObservacao.setForeground(COR_PRINCIPAL);
		lblObservacao.setBounds(50, 650, 110, 25);
		abaAgenda.add(lblObservacao);

		JTextArea txtObsArea = new JTextArea("");
		txtObsArea.setFont(FONTE_PADRAO);
		txtObsArea.setLineWrap(true);       
		txtObsArea.setWrapStyleWord(true);  
		txtObsArea.setBackground(new Color(255, 254, 220)); 

		final JScrollPane scrollObs = new JScrollPane(txtObsArea);
		scrollObs.setBounds(50, 680, 750, 50); 
		scrollObs.setBorder(BorderFactory.createLineBorder(COR_PRINCIPAL, 2));
		abaAgenda.add(scrollObs);

		final JButton btnMostrarOcultarObs = new JButton("Ocultar");
		btnMostrarOcultarObs.setFont(new Font("Segoe UI", Font.BOLD, 11));
		btnMostrarOcultarObs.setBounds(170, 651, 90, 23);
		btnMostrarOcultarObs.setFocusable(false);
		btnMostrarOcultarObs.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				boolean visivel = scrollObs.isVisible();
				scrollObs.setVisible(!visivel);
				separator.setVisible(!visivel);
				
				if (visivel) {
					btnMostrarOcultarObs.setText("Visualizar");
				} else {
					btnMostrarOcultarObs.setText("Ocultar");
				}
				abaAgenda.repaint();
			}
		});
		abaAgenda.add(btnMostrarOcultarObs);

		abaAgenda.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				int larguraJanela = abaAgenda.getWidth();
				if (larguraJanela <= 0) return;

				lblTitulo.setBounds(10, 11, larguraJanela - 20, 40);
				int espacoDisponivel = larguraJanela - colunaInicialX - 40; 
				int novaLarguraColuna = espacoDisponivel / dias.length;
				if (novaLarguraColuna < 50) novaLarguraColuna = 50;

				for (int i = 0; i < listaLabelsDias.size(); i++) {
					listaLabelsDias.get(i).setBounds(colunaInicialX + (i * novaLarguraColuna) + 5, 70, novaLarguraColuna - 8, 30);
				}

				for (int h = 0; h < horarios.length; h++) {
					for (int d = 0; d < dias.length; d++) {
						JTextField txtAgend = gridCamposTexto[h][d];
						JButton btnAdd = gridBotoesAdicionar[h][d];
						if (txtAgend != null && btnAdd != null) {
							txtAgend.setBounds(colunaInicialX + (d * novaLarguraColuna) + 5, AppY + (h * alturaLinha), novaLarguraColuna - 42, 30);
							btnAdd.setBounds(colunaInicialX + (d * novaLarguraColuna) + novaLarguraColuna - 35, AppY + (h * alturaLinha), 32, 30);
						}
					}
				}
				int larguraObs = larguraJanela - 100; 
				if (larguraObs > 100) {
					separator.setBounds(50, 640, larguraObs, 2);
					scrollObs.setBounds(50, 680, larguraObs, 50);
				}
				abaAgenda.validate();
			}
		});
	}

	/**
	 * ABA 3: Controle Financeiro
	 */
	private void configurarAbaPagamentos() {
		abaPagamentos.setLayout(new BorderLayout());
		abaPagamentos.setBackground(Color.WHITE);

		JLabel lblTituloFin = new JLabel("Controle de Pagamentos e Mensalidades", SwingConstants.CENTER);
		lblTituloFin.setFont(new Font("Segoe UI", Font.BOLD, 22));
		lblTituloFin.setForeground(new Color(34, 139, 34)); 
		lblTituloFin.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
		abaPagamentos.add(lblTituloFin, BorderLayout.NORTH);

		String[] colunasFin = {"Aluno", "Mês Referência", "Valor da Mensalidade", "Data Pagamento", "Vencimento", "Status do Recebimento"};
		
		modeloTabelaPagamentos = new DefaultTableModel(colunasFin, 0) {
			@Override
			public boolean isCellEditable(int row, int column) { 
				return column == 2 || column == 4; 
			}
		};
		tabelaPagamentos = new JTable(modeloTabelaPagamentos);
		tabelaPagamentos.setFont(FONTE_PADRAO);
		tabelaPagamentos.setRowHeight(30);
		tabelaPagamentos.getTableHeader().setFont(FONTE_NEGRITO);

		modeloTabelaPagamentos.addRow(new Object[]{"ANA JULIA", "Junho", "R$ 250,00", "10/06/2026", "10/06/2026", "PAGO"});
		modeloTabelaPagamentos.addRow(new Object[]{"LUIS", "Junho", "R$ 250,00", "12/06/2026", "10/06/2026", "PAGO"});
		modeloTabelaPagamentos.addRow(new Object[]{"HEITOR", "Junho", "R$ 250,00", "---", "10/06/2026", "PENDENTE"});
		modeloTabelaPagamentos.addRow(new Object[]{"EMANUELY", "Junho", "R$ 250,00", "09/06/2026", "10/06/2026", "PAGO"});

		JScrollPane scrollPagamentos = new JScrollPane(tabelaPagamentos);
		abaPagamentos.add(scrollPagamentos, BorderLayout.CENTER);

		JPanel painelAcoesFin = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
		painelAcoesFin.setBackground(Color.GRAY);

		JButton btnAlterarValor = new JButton("Editar Valor Selecionado");
		btnAlterarValor.setFont(FONTE_NEGRITO);
		btnAlterarValor.setFocusable(false);
		btnAlterarValor.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int linhaSel = tabelaPagamentos.getSelectedRow();
				if(linhaSel >= 0) {
					String valorAtual = (String) modeloTabelaPagamentos.getValueAt(linhaSel, 2);
					String novoValor = JOptionPane.showInputDialog(frame, "Digite o novo valor da mensalidade:", valorAtual);
					
					if(novoValor != null && !novoValor.trim().isEmpty()) {
						String valorFormatado = novoValor.trim();
						if(!valorFormatado.toUpperCase().contains("R$")) {
							valorFormatado = "R$ " + valorFormatado;
						}
						modeloTabelaPagamentos.setValueAt(valorFormatado, linhaSel, 2);
					}
				} else {
					JOptionPane.showMessageDialog(frame, "Selecione uma linha da tabela para alterar o valor.", "Aviso", JOptionPane.WARNING_MESSAGE);
				}
			}
		});
		painelAcoesFin.add(btnAlterarValor);

		JButton btnMudarStatus = new JButton("Alternar Status (Pago / Pendente)");
		btnMudarStatus.setFont(FONTE_NEGRITO);
		btnMudarStatus.setFocusable(false);
		btnMudarStatus.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				int linhaSel = tabelaPagamentos.getSelectedRow();
				if(linhaSel >= 0) {
					String statusAtual = (String) modeloTabelaPagamentos.getValueAt(linhaSel, 5);
					String nomeAluno = (String) modeloTabelaPagamentos.getValueAt(linhaSel, 0);
					String valorMensalidade = (String) modeloTabelaPagamentos.getValueAt(linhaSel, 2);
					String dataVencimentoAtual = (String) modeloTabelaPagamentos.getValueAt(linhaSel, 4);
					
					if(statusAtual.equals("PAGO")) {
						modeloTabelaPagamentos.setValueAt("PENDENTE", linhaSel, 5);
						modeloTabelaPagamentos.setValueAt("---", linhaSel, 3);
					} else {
						SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
						String dataHoje = sdf.format(new Date());
						
						modeloTabelaPagamentos.setValueAt("PAGO", linhaSel, 5);
						modeloTabelaPagamentos.setValueAt(dataHoje, linhaSel, 3);
						
						String[] meses = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", 
						                  "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
						
						String proximoMes = (String) JOptionPane.showInputDialog(
								frame, 
								"Pagamento de " + nomeAluno + " confirmado hoje (" + dataHoje + ")!\nSelecione o próximo mês a ser gerado:", 
								"Automação Financeira", 
								JOptionPane.QUESTION_MESSAGE, 
								null, 
								meses, 
								"Julho"
						);
						
						if(proximoMes != null) {
							boolean jaExiste = false;
							for (int i = 0; i < modeloTabelaPagamentos.getRowCount(); i++) {
								String tabAluno = (String) modeloTabelaPagamentos.getValueAt(i, 0);
								String tabMes = (String) modeloTabelaPagamentos.getValueAt(i, 1);
								if(tabAluno.equalsIgnoreCase(nomeAluno) && tabMes.equalsIgnoreCase(proximoMes)) {
									jaExiste = true;
									break;
								}
							}
							
							if(!jaExiste) {
								String proximoVencimento = dataVencimentoAtual;
								try {
									Calendar cal = Calendar.getInstance();
									cal.setTime(sdf.parse(dataVencimentoAtual));
									cal.add(Calendar.MONTH, 1);
									proximoVencimento = sdf.format(cal.getTime());
								} catch (Exception ex) {
									Calendar cal = Calendar.getInstance();
									cal.add(Calendar.MONTH, 1);
									proximoVencimento = sdf.format(cal.getTime());
								}

								modeloTabelaPagamentos.addRow(new Object[]{nomeAluno, proximoMes, valorMensalidade, "---", proximoVencimento, "PENDENTE"});
								JOptionPane.showMessageDialog(frame, "Novo ciclo criado para " + proximoMes + ".\nVencimento: " + proximoVencimento);
							} else {
								JOptionPane.showMessageDialog(frame, "O mês de " + proximoMes + " já está lançado para este aluno.", "Aviso", JOptionPane.WARNING_MESSAGE);
							}
						}
					}
				} else {
					JOptionPane.showMessageDialog(frame, "Selecione uma linha da tabela para alterar o status.", "Aviso", JOptionPane.WARNING_MESSAGE);
				}
			}
		});
		painelAcoesFin.add(btnMudarStatus);
		abaPagamentos.add(painelAcoesFin, BorderLayout.SOUTH);
	}
}