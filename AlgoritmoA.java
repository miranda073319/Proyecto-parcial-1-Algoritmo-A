import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class AlgoritmoA extends JFrame {
    private static final int ROWS = 15;
    private static final int COLS = 15;
    private static final int CELL_SIZE = 40;

    private Node[][] grid;
    private Node startNode;
    private Node endNode;

    private JPanel gridPanel;
    private JComboBox<String> modeMenu;
    private JButton btnFindPath;
    private JButton btnClearPath;
    private JButton btnReset;

    private enum Mode {
        BLOCK, ERASE, START, END
    }

    private Mode currentMode = Mode.BLOCK;

    private boolean pathFound = false;
    private List<Node> currentPath = new ArrayList<>();

    public AlgoritmoA() {
        setTitle("Búsqueda de Ruta A* - 15x15");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initializeGrid();

        gridPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g);
            }
        };
        gridPanel.setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouse(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouse(e);
            }
        };
        gridPanel.addMouseListener(mouseAdapter);
        gridPanel.addMouseMotionListener(mouseAdapter);

        add(gridPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        modeMenu = new JComboBox<>(new String[] { "Colocar Bloqueo (Negro)", "Borrar Bloqueo (Blanco)", "Inicio (Azul)",
                "Destino (Rojo)" });
        modeMenu.addActionListener(e -> {
            int idx = modeMenu.getSelectedIndex();
            if (idx == 0)
                currentMode = Mode.BLOCK;
            else if (idx == 1)
                currentMode = Mode.ERASE;
            else if (idx == 2)
                currentMode = Mode.START;
            else if (idx == 3)
                currentMode = Mode.END;
        });

        btnFindPath = new JButton("Buscar Ruta (A*)");
        btnFindPath.addActionListener(e -> findPath());

        btnClearPath = new JButton("Limpiar Ruta");
        btnClearPath.addActionListener(e -> clearPath());

        btnReset = new JButton("Reiniciar Cuadricula");
        btnReset.addActionListener(e -> resetGrid());

        controlPanel.add(new JLabel("Modo: "));
        controlPanel.add(modeMenu);
        controlPanel.add(btnFindPath);
        controlPanel.add(btnClearPath);
        controlPanel.add(btnReset);

        add(controlPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    private void initializeGrid() {
        grid = new Node[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c] = new Node(r, c);
            }
        }
        // Configuración inicial de inicio y destino
        startNode = grid[0][0];
        endNode = grid[ROWS - 1][COLS - 1];
    }

    private void handleMouse(MouseEvent e) {
        int c = e.getX() / CELL_SIZE;
        int r = e.getY() / CELL_SIZE;

        if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
            Node node = grid[r][c];
            if (currentMode == Mode.BLOCK) {
                if (node != startNode && node != endNode) {
                    node.isBlocked = true;
                }
            } else if (currentMode == Mode.ERASE) {
                node.isBlocked = false;
            } else if (currentMode == Mode.START) {
                if (!node.isBlocked && node != endNode) {
                    startNode = node;
                }
            } else if (currentMode == Mode.END) {
                if (!node.isBlocked && node != startNode) {
                    endNode = node;
                }
            }
            clearPath(); // Limpiar ruta previa al modificar la cuadrícula
        }
    }

    private void drawGrid(Graphics g) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Node node = grid[r][c];

                if (node == startNode) {
                    g.setColor(Color.BLUE);
                } else if (node == endNode) {
                    g.setColor(Color.RED);
                } else if (node.isBlocked) {
                    g.setColor(Color.BLACK);
                } else if (currentPath.contains(node)) {
                    g.setColor(pathFound ? Color.GREEN : Color.YELLOW);
                } else {
                    g.setColor(Color.WHITE);
                }

                g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                g.setColor(Color.GRAY);
                g.drawRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    private void clearPath() {
        currentPath.clear();
        pathFound = false;
        gridPanel.repaint();
    }

    private void resetGrid() {
        initializeGrid();
        clearPath();
    }

    private void findPath() {
        clearPath();

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                grid[r][c].gCost = Integer.MAX_VALUE;
                grid[r][c].hCost = 0;
                grid[r][c].parent = null;
            }
        }

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(Node::fCost));
        Set<Node> closedSet = new HashSet<>();

        startNode.gCost = 0;
        startNode.hCost = getDistance(startNode, endNode);
        openSet.add(startNode);

        Node closestNode = startNode;
        int minHCost = startNode.hCost;

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current == endNode) {
                pathFound = true;
                retracePath(startNode, endNode);
                return;
            }

            closedSet.add(current);

            // Mantener el nodo más cercano al destino en caso de no encontrar ruta
            if (current.hCost < minHCost) {
                closestNode = current;
                minHCost = current.hCost;
            }

            for (Node neighbor : getNeighbors(current)) {
                if (neighbor.isBlocked || closedSet.contains(neighbor)) {
                    continue;
                }

                int newMovementCostToNeighbor = current.gCost + 10; // Distancia Vertical/Horizontal
                if (newMovementCostToNeighbor < neighbor.gCost || !openSet.contains(neighbor)) {
                    neighbor.gCost = newMovementCostToNeighbor;
                    neighbor.hCost = getDistance(neighbor, endNode);
                    neighbor.parent = current;

                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                    } else {
                        // Reordenar la cola ya que el costo ha cambiado
                        openSet.remove(neighbor);
                        openSet.add(neighbor);
                    }
                }
            }
        }

        // Si la cola se vacía sin llegar al destino, trazamos ruta al nodo más cercano
        pathFound = false;
        retracePath(startNode, closestNode);
    }

    private void retracePath(Node start, Node end) {
        List<Node> path = new ArrayList<>();
        Node current = end;

        while (current != start && current != null) {
            path.add(current);
            current = current.parent;
        }

        Collections.reverse(path);

        // Evitar pintar sobre el nodo destino y origen
        if (pathFound && !path.isEmpty()) {
            path.remove(path.size() - 1);
        }

        currentPath = path;
        gridPanel.repaint();
    }

    private int getDistance(Node nodeA, Node nodeB) {
        // Distancia Manhattan (no se permiten diagonales)
        int dstX = Math.abs(nodeA.c - nodeB.c);
        int dstY = Math.abs(nodeA.r - nodeB.r);
        return 10 * (dstX + dstY);
    }

    private List<Node> getNeighbors(Node node) {
        List<Node> neighbors = new ArrayList<>();

        int[] dr = { -1, 1, 0, 0 }; // Arriba, Abajo, Izquierda, Derecha
        int[] dc = { 0, 0, -1, 1 };

        for (int i = 0; i < 4; i++) {
            int newR = node.r + dr[i];
            int newC = node.c + dc[i];

            if (newR >= 0 && newR < ROWS && newC >= 0 && newC < COLS) {
                neighbors.add(grid[newR][newC]);
            }
        }
        return neighbors;
    }

    private static class Node {
        int r, c;
        boolean isBlocked = false;
        int gCost;
        int hCost;
        Node parent;

        public Node(int r, int c) {
            this.r = r;
            this.c = c;
        }

        public int fCost() {
            return gCost + hCost;
        }
    }

    public static void main(String[] args) {
        new AlgoritmoA().setVisible(true);
    }
}
