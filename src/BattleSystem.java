import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Random;

// ---------------------------------------------------------
// CLASS: Skill
// Represents an attack move. It can be PHYSICAL or SPECIAL.
// ---------------------------------------------------------
class Skill {
    String name;
    int power;
    String type; // "Physical" or "Special"

    public Skill(String name, int power, String type) {
        this.name = name;
        this.power = power;
        this.type = type;
    }
}

// ---------------------------------------------------------
// CLASS: GameCharacter
// Represents both the Player and the NPCs.
// Holds stats: HP, Attack, Defense, Sp. Atk, Sp. Def
// ---------------------------------------------------------
class GameCharacter {
    String name;
    int maxHp;
    int currentHp;
    int attack;     // Physical Attack
    int defense;    // Physical Defense
    int spAttack;   // Special Attack
    int spDefense;  // Special Defense
    ArrayList<Skill> skills;

    public GameCharacter(String name) {
        this.name = name;
        this.skills = new ArrayList<>();
        generateRandomStats(); // Automatically generate stats when created
        generateRandomSkills(); // Automatically assign 3 random skills
    }

    // Generates stats between 50 and 100 roughly
    private void generateRandomStats() {
        Random rand = new Random();
        this.maxHp = rand.nextInt(51) + 150; // HP between 150 and 200
        this.currentHp = this.maxHp;
        this.attack = rand.nextInt(51) + 50; // Stats between 50 and 100
        this.defense = rand.nextInt(51) + 50;
        this.spAttack = rand.nextInt(51) + 50;
        this.spDefense = rand.nextInt(51) + 50;
    }

    // Assigns random skills from a master list
    private void generateRandomSkills() {
        String[] physNames = {"Slash", "Punch", "Kick", "Bash", "Strike"};
        String[] specNames = {"Fireball", "Ice Beam", "Thunder", "Wind Blade", "Shadow"};
        Random rand = new Random();

        // Add 2 Physical Skills
        for(int i=0; i<2; i++) {
            this.skills.add(new Skill(physNames[rand.nextInt(physNames.length)], rand.nextInt(30) + 40, "Physical"));
        }
        // Add 1 Special Skill
        this.skills.add(new Skill(specNames[rand.nextInt(specNames.length)], rand.nextInt(30) + 40, "Special"));
    }

    public boolean isAlive() {
        return currentHp > 0;
    }

    // Logic to take damage based on incoming damage
    public void takeDamage(int dmg) {
        this.currentHp -= dmg;
        if (this.currentHp < 0) this.currentHp = 0;
    }
}

// ---------------------------------------------------------
// MAIN CLASS: BattleSystem
// Handles the GUI and the Game Logic
// ---------------------------------------------------------
public class BattleSystem extends JFrame {

    // GUI Components
    private JTextArea battleLog;
    private JLabel lblPlayerName, lblPlayerHP, lblPlayerStats;
    private JLabel lblEnemyName, lblEnemyHP, lblEnemyStats;
    private JLabel lblLocation;
    private JButton btnSkill1, btnSkill2, btnSkill3, btnNewBattle;
    private JTextField txtPlayerNameInput;
    private JButton btnStartGame;
    private JPanel battlePanel, setupPanel;

    // Game Data
    private GameCharacter player;
    private GameCharacter currentEnemy;
    private Random random = new Random();

    // List of 20 NPC Names to pick from
    private String[] npcNames = {
            "Goblin King", "Dark Knight", "Forest Witch", "Orc Berserker", "Bandit Leader",
            "Stone Golem", "Fire Spirit", "Ice Queen", "Necromancer", "Holy Paladin",
            "Shadow Assassin", "Werewolf", "Vampire Lord", "Swamp Thing", "Desert Raider",
            "Cyber Ninja", "Mech Warrior", "Dragon Hatchling", "Skeleton King", "Void Walker"
    };

    // List of Locations
    private String[] locations = {
            "Dark Forest", "Ancient Arena", "Volcano Edge", "Frozen Tundra", "Cyber City", "Haunted Castle"
    };

    public BattleSystem() {
        // --- Window Setup ---
        setTitle("Battle System - Java GUI");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center window
        setLayout(new CardLayout()); // Use CardLayout to switch between Name Input and Battle

        // --- 1. Setup Panel (User enters name) ---
        setupPanel = new JPanel();
        setupPanel.setLayout(new GridBagLayout());
        setupPanel.setBackground(new Color(40, 44, 52)); // Dark theme

        JLabel lblEnterName = new JLabel("Enter your Hero's Name:");
        lblEnterName.setForeground(Color.WHITE);
        lblEnterName.setFont(new Font("Arial", Font.BOLD, 24));

        txtPlayerNameInput = new JTextField(15);
        txtPlayerNameInput.setFont(new Font("Arial", Font.PLAIN, 18));

        btnStartGame = new JButton("Enter the Battle");
        btnStartGame.setFont(new Font("Arial", Font.BOLD, 16));
        btnStartGame.addActionListener(e -> initGame()); // When clicked, start game

        // Add components to Setup Panel
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0;
        setupPanel.add(lblEnterName, gbc);
        gbc.gridy = 1;
        setupPanel.add(txtPlayerNameInput, gbc);
        gbc.gridy = 2;
        setupPanel.add(btnStartGame, gbc);

        // --- 2. Battle Panel (Main Game) ---
        battlePanel = new JPanel(new BorderLayout());

        // Top: Location
        lblLocation = new JLabel("Location: Unknown", SwingConstants.CENTER);
        lblLocation.setFont(new Font("Serif", Font.BOLD, 28));
        lblLocation.setOpaque(true);
        lblLocation.setBackground(new Color(200, 200, 200));
        battlePanel.add(lblLocation, BorderLayout.NORTH);

        // Center: Stats
        JPanel centerPanel = new JPanel(new GridLayout(1, 2));

        // Player Side
        JPanel playerPanel = new JPanel(new GridLayout(4, 1));
        playerPanel.setBorder(BorderFactory.createTitledBorder("YOU"));
        lblPlayerName = new JLabel("Name: ");
        lblPlayerHP = new JLabel("HP: ");
        lblPlayerHP.setForeground(Color.BLUE);
        lblPlayerHP.setFont(new Font("Arial", Font.BOLD, 20));
        lblPlayerStats = new JLabel("Stats: ");
        playerPanel.add(lblPlayerName);
        playerPanel.add(lblPlayerHP);
        playerPanel.add(lblPlayerStats);

        // Enemy Side
        JPanel enemyPanel = new JPanel(new GridLayout(4, 1));
        enemyPanel.setBorder(BorderFactory.createTitledBorder("ENEMY"));
        lblEnemyName = new JLabel("Name: ");
        lblEnemyHP = new JLabel("HP: ");
        lblEnemyHP.setForeground(Color.RED);
        lblEnemyHP.setFont(new Font("Arial", Font.BOLD, 20));
        lblEnemyStats = new JLabel("Stats: ");
        enemyPanel.add(lblEnemyName);
        enemyPanel.add(lblEnemyHP);
        enemyPanel.add(lblEnemyStats);

        centerPanel.add(playerPanel);
        centerPanel.add(enemyPanel);
        battlePanel.add(centerPanel, BorderLayout.CENTER);

        // Bottom: Controls and Log
        JPanel bottomPanel = new JPanel(new BorderLayout());

        battleLog = new JTextArea(8, 50);
        battleLog.setEditable(false);
        battleLog.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(battleLog);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnSkill1 = new JButton("Skill 1");
        btnSkill2 = new JButton("Skill 2");
        btnSkill3 = new JButton("Skill 3");
        btnNewBattle = new JButton("Next Opponent >>");
        btnNewBattle.setEnabled(false); // Disabled until enemy dies

        // Add Action Listeners to buttons
        btnSkill1.addActionListener(e -> performTurn(0));
        btnSkill2.addActionListener(e -> performTurn(1));
        btnSkill3.addActionListener(e -> performTurn(2));
        btnNewBattle.addActionListener(e -> spawnNewEnemy());

        buttonPanel.add(btnSkill1);
        buttonPanel.add(btnSkill2);
        buttonPanel.add(btnSkill3);
        buttonPanel.add(btnNewBattle);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        battlePanel.add(bottomPanel, BorderLayout.SOUTH);

        // Add panels to main frame
        add(setupPanel, "Setup");
        add(battlePanel, "Battle");
    }

    // --- LOGIC: Initialize Game ---
    private void initGame() {
        String name = txtPlayerNameInput.getText();
        if(name.trim().isEmpty()) name = "Hero";

        // Create User Character (Random stats generated inside constructor)
        player = new GameCharacter(name);

        // Update Skill Buttons with generated skill names
        btnSkill1.setText(player.skills.get(0).name + " (" + player.skills.get(0).type + ")");
        btnSkill2.setText(player.skills.get(1).name + " (" + player.skills.get(1).type + ")");
        btnSkill3.setText(player.skills.get(2).name + " (" + player.skills.get(2).type + ")");

        // Switch to Battle View
        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "Battle");

        // Spawn first enemy
        spawnNewEnemy();
    }

    // --- LOGIC: Spawn Enemy ---
    private void spawnNewEnemy() {
        // Pick random name from the 20 NPC list
        String enemyName = npcNames[random.nextInt(npcNames.length)];
        currentEnemy = new GameCharacter(enemyName);

        // Pick random location
        String loc = locations[random.nextInt(locations.length)];
        lblLocation.setText("Battle at: " + loc);

        // Reset UI
        btnNewBattle.setEnabled(false);
        enableSkillButtons(true);
        battleLog.setText(""); // Clear log
        log("A wild " + enemyName + " appeared!");
        log("FIGHT!");

        updateUI();
    }

    // --- LOGIC: Calculate Damage ---
    private int calculateDamage(GameCharacter attacker, GameCharacter defender, Skill skill) {
        double damage = 0;

        // Logic: (Attack / Defense) * SkillPower * RandomFactor
        if(skill.type.equals("Physical")) {
            // Use Attack vs Defense
            double ratio = (double)attacker.attack / (double)defender.defense;
            damage = ratio * skill.power * 0.5; // 0.5 is a balancing factor
        } else {
            // Use Sp.Atk vs Sp.Def
            double ratio = (double)attacker.spAttack / (double)defender.spDefense;
            damage = ratio * skill.power * 0.5;
        }

        // Add a little randomness (0.8 to 1.2 multiplier)
        double variance = 0.8 + (1.2 - 0.8) * random.nextDouble();
        damage = damage * variance;

        return (int) Math.max(1, damage); // Minimum 1 damage
    }

    // --- LOGIC: Turn Execution ---
    private void performTurn(int skillIndex) {
        if(!player.isAlive() || !currentEnemy.isAlive()) return;

        // 1. Player Attacks
        Skill chosenSkill = player.skills.get(skillIndex);
        int damageToEnemy = calculateDamage(player, currentEnemy, chosenSkill);
        currentEnemy.takeDamage(damageToEnemy);

        log(player.name + " used " + chosenSkill.name + "! Dealt " + damageToEnemy + " dmg.");

        updateUI();

        // Check if Enemy Died
        if (!currentEnemy.isAlive()) {
            log(currentEnemy.name + " was defeated!");
            log("--- YOU WIN! ---");
            player.currentHp = player.maxHp;   // <--- This restores the HP
            log("HP fully restored!");         // Optional: Tells the user
            updateUI();
            btnNewBattle.setEnabled(true);
            enableSkillButtons(false);
            return;
        }

        // 2. Enemy Attacks (Simple AI: Random Skill)
        Skill enemySkill = currentEnemy.skills.get(random.nextInt(currentEnemy.skills.size()));
        int damageToPlayer = calculateDamage(currentEnemy, player, enemySkill);
        player.takeDamage(damageToPlayer);

        log(currentEnemy.name + " used " + enemySkill.name + "! Dealt " + damageToPlayer + " dmg.");

        updateUI();

        // Check if Player Died
        if (!player.isAlive()) {
            log(player.name + " has fainted...");
            log("--- GAME OVER ---");
            enableSkillButtons(false);
            JOptionPane.showMessageDialog(this, "Game Over! Restart to try again.");
            System.exit(0);
        }
    }

    // --- Helper Methods ---
    private void updateUI() {
        // Update Player Labels
        lblPlayerName.setText("Name: " + player.name);
        lblPlayerHP.setText("HP: " + player.currentHp + " / " + player.maxHp);
        lblPlayerStats.setText("<html>Atk: " + player.attack + " | Def: " + player.defense +
                "<br>SpA: " + player.spAttack + " | SpD: " + player.spDefense + "</html>");

        // Update Enemy Labels
        lblEnemyName.setText("Name: " + currentEnemy.name);
        lblEnemyHP.setText("HP: " + currentEnemy.currentHp + " / " + currentEnemy.maxHp);
        lblEnemyStats.setText("<html>Atk: " + currentEnemy.attack + " | Def: " + currentEnemy.defense +
                "<br>SpA: " + currentEnemy.spAttack + " | SpD: " + currentEnemy.spDefense + "</html>");
    }

    private void log(String message) {
        battleLog.append(message + "\n");
        // Auto-scroll to bottom
        battleLog.setCaretPosition(battleLog.getDocument().getLength());
    }

    private void enableSkillButtons(boolean enabled) {
        btnSkill1.setEnabled(enabled);
        btnSkill2.setEnabled(enabled);
        btnSkill3.setEnabled(enabled);
    }

    // Main Method to Run the Application
    public static void main(String[] args) {
        // Ensure GUI runs on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new BattleSystem().setVisible(true);
        });
    }
}