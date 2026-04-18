import tkinter as tk
import random
import time

# Constants
WIDTH = 600
HEIGHT = 600
GRID_SIZE = 20
INITIAL_SPEED = 150  # milliseconds between updates (lower = faster)
MAX_OBSTACLES = 10   # Maximum number of obstacles generated at start

# Colors
BACKGROUND_COLOR = "#2C3E50"  # Dark blue-gray background
SNAKE_COLOR = "#27AE60"       # Green snake
OBSTACLE_COLOR = "#7D3C98"    # Purple obstacles
FOOD_COLOR_1 = "#E74C3C"      # Red food (adds 1 unit)
FOOD_COLOR_2 = "#F1C40F"      # Yellow food (adds 2 units)
FOOD_COLOR_3 = "#3498DB"      # Blue food (increases speed)
FOOD_COLOR_4 = "#9B59B6"      # Purple food (decreases speed)
TEXT_COLOR = "#ECF0F1"        # Light gray text
BUTTON_COLOR = "#2980B9"      # Button background
BUTTON_TEXT_COLOR = "#FFFFFF" # Button text color

class Snake:
    def __init__(self, canvas):
        self.canvas = canvas
        self.body = [(5, 5), (4, 5), (3, 5)]  # Initial snake body positions
        self.direction = "Right"  # Initial direction
        self.blocks = []  # Canvas rectangles representing snake body
        self.new_direction = "Right"  # Direction to be applied next
        self.grow_flag = 0  # How many segments to grow
        
    def draw(self):
        # Clear previous blocks
        for block in self.blocks:
            self.canvas.delete(block)
        
        self.blocks = []
        # Draw snake body
        for x, y in self.body:
            block = self.canvas.create_rectangle(
                x * GRID_SIZE, y * GRID_SIZE,
                (x + 1) * GRID_SIZE, (y + 1) * GRID_SIZE,
                fill=SNAKE_COLOR, outline="",
                tags="game_element"  # Add tag for easy cleanup
            )
            self.blocks.append(block)
    
    def change_direction(self, new_direction):
        # Prevent 180-degree turns
        opposites = {"Right": "Left", "Left": "Right", "Up": "Down", "Down": "Up"}
        if new_direction != opposites[self.direction]:
            self.new_direction = new_direction
    
    def move(self):
        # Update direction
        self.direction = self.new_direction
        
        # Get current head position
        head_x, head_y = self.body[0]
        
        # Calculate new head position based on direction
        if self.direction == "Right":
            new_head = (head_x + 1, head_y)
        elif self.direction == "Left":
            new_head = (head_x - 1, head_y)
        elif self.direction == "Up":
            new_head = (head_x, head_y - 1)
        elif self.direction == "Down":
            new_head = (head_x, head_y + 1)
        
        # Insert new head at the beginning
        self.body.insert(0, new_head)
        
        # Remove tail if not growing
        if self.grow_flag > 0:
            self.grow_flag -= 1
        else:
            self.body.pop()
        
        # Redraw snake
        self.draw()
        
        return new_head
    
    def check_collision(self, head, obstacles):
        # Check boundary collision
        x, y = head
        if x < 0 or x >= WIDTH // GRID_SIZE or y < 0 or y >= HEIGHT // GRID_SIZE:
            return True
        
        # Check self collision (excluding head)
        if head in self.body[1:]:
            return True
            
        # Check obstacle collision
        if head in obstacles:
            return True
        
        return False
    
    def grow(self, amount):
        self.grow_flag += amount

class Food:
    def __init__(self, canvas):
        self.canvas = canvas
        self.position = (0, 0)
        self.type = 1  # 1: +1 length, 2: +2 length, 3: increase speed, 4: decrease speed
        self.block = None
    
    def place_food(self, snake_body, obstacles):
        if snake_body is None:
            snake_body = []
        
        # Remove previous food
        if self.block:
            self.canvas.delete(self.block)
        
        # Randomly determine food type
        self.type = random.choices([1, 2, 3, 4], weights=[40, 30, 15, 15], k=1)[0]
        
        # Find a position that's not occupied by the snake or obstacles
        max_x = WIDTH // GRID_SIZE - 1
        max_y = HEIGHT // GRID_SIZE - 1
        
        while True:
            self.position = (random.randint(0, max_x), random.randint(0, max_y))
            if self.position not in snake_body and self.position not in obstacles:
                break
        
        # Draw food based on type
        if self.type == 1:
            color = FOOD_COLOR_1  # Red - adds 1 unit
        elif self.type == 2:
            color = FOOD_COLOR_2  # Yellow - adds 2 units
        elif self.type == 3:
            color = FOOD_COLOR_3  # Blue - increases speed
        else:
            color = FOOD_COLOR_4  # Purple - decreases speed
            
        x, y = self.position
        self.block = self.canvas.create_oval(
            x * GRID_SIZE, y * GRID_SIZE,
            (x + 1) * GRID_SIZE, (y + 1) * GRID_SIZE,
            fill=color, outline="",
            tags="game_element"  # Add tag for easy cleanup
        )

class Obstacle:
    def __init__(self, canvas):
        self.canvas = canvas
        self.positions = []
        self.blocks = []
        
    def generate(self, snake_body, count):
        # Clear previous obstacles
        for block in self.blocks:
            self.canvas.delete(block)
            
        self.positions = []
        self.blocks = []
        
        # Generate new obstacles
        max_x = WIDTH // GRID_SIZE - 1
        max_y = HEIGHT // GRID_SIZE - 1
        
        # Safe zone around snake initial position
        safe_zone = [(5, 5), (4, 5), (3, 5), (6, 5), (5, 4), (5, 6)]
        
        for _ in range(count):
            while True:
                pos = (random.randint(0, max_x), random.randint(0, max_y))
                # Make sure obstacles don't overlap with snake or safe zone
                if pos not in snake_body and pos not in self.positions and pos not in safe_zone:
                    break
                    
            self.positions.append(pos)
            
        # Draw obstacles
        for x, y in self.positions:
            block = self.canvas.create_rectangle(
                x * GRID_SIZE, y * GRID_SIZE,
                (x + 1) * GRID_SIZE, (y + 1) * GRID_SIZE,
                fill=OBSTACLE_COLOR, outline="",
                tags="game_element"  # Add tag for easy cleanup
            )
            self.blocks.append(block)

class Button:
    def __init__(self, canvas, x, y, width, height, text, command):
        self.canvas = canvas
        self.x = x
        self.y = y
        self.width = width
        self.height = height
        self.command = command
        
        # Create button rectangle
        self.rect = canvas.create_rectangle(
            x, y, x + width, y + height,
            fill=BUTTON_COLOR, outline="#1F618D",
            tags="menu"
        )
        
        # Create button text
        self.text = canvas.create_text(
            x + width // 2, y + height // 2,
            text=text, fill=BUTTON_TEXT_COLOR,
            font=("Helvetica", 14, "bold"),
            tags="menu"
        )
        
        # Bind events
        canvas.tag_bind(self.rect, "<Button-1>", self._on_click)
        canvas.tag_bind(self.text, "<Button-1>", self._on_click)
        
    def _on_click(self, event):
        self.command()

class Game:
    def __init__(self, root):
        self.root = root
        self.root.title("Snake Game")
        self.root.geometry(f"{WIDTH}x{HEIGHT}")
        self.root.resizable(False, False)
        self.root.configure(background=BACKGROUND_COLOR)
        
        self.canvas = tk.Canvas(root, width=WIDTH, height=HEIGHT, bg=BACKGROUND_COLOR, highlightthickness=0)
        self.canvas.pack()
        
        # Initialize game objects
        self.snake = None
        self.food = None
        self.obstacles = None
        self.is_running = False
        self.game_speed = INITIAL_SPEED
        self.start_time = 0
        self.game_time = 0
        self.in_menu = True
        
        # Create start menu
        self.show_menu()
        
        # Bind keys
        self.root.bind("<Up>", lambda event: self.handle_direction_key("Up"))
        self.root.bind("<Down>", lambda event: self.handle_direction_key("Down"))
        self.root.bind("<Left>", lambda event: self.handle_direction_key("Left"))
        self.root.bind("<Right>", lambda event: self.handle_direction_key("Right"))
        self.root.bind("<space>", lambda event: self.start_game() if not self.is_running and not self.in_menu else None)
        
    def show_menu(self):
        self.in_menu = True
        self.clear_canvas()
        
        # Draw game title
        self.canvas.create_text(
            WIDTH // 2, HEIGHT // 4,
            text="Snake Game",
            fill=TEXT_COLOR,
            font=("Helvetica", 36, "bold"),
            tags="menu"
        )
        
        # Create buttons
        btn_width = 200
        btn_height = 50
        btn_x = WIDTH // 2 - btn_width // 2
        
        Button(
            self.canvas, 
            btn_x, HEIGHT // 2, 
            btn_width, btn_height, 
            "Start Game", 
            self.start_game
        )
        
        Button(
            self.canvas, 
            btn_x, HEIGHT // 2 + btn_height + 20, 
            btn_width, btn_height, 
            "Exit Game", 
            self.root.destroy
        )
        
        # Draw instructions
        y_pos = HEIGHT * 3 // 4
        instructions = [
            "Game Controls:",
            "Arrow keys to change direction",
            "",
            "Food Types:",
            "Red: +1 Length  |  Yellow: +2 Length",
            "Blue: Speed Up  |  Purple: Slow Down"
        ]
        
        for line in instructions:
            self.canvas.create_text(
                WIDTH // 2, y_pos,
                text=line,
                fill=TEXT_COLOR,
                font=("Helvetica", 12),
                tags="menu"
            )
            y_pos += 25
    
    def handle_direction_key(self, direction):
        if self.is_running and self.snake:
            self.snake.change_direction(direction)
    
    def clear_canvas(self):
        # Clear all game elements from canvas
        self.canvas.delete("game_element")
        self.canvas.delete("message")
        self.canvas.delete("menu")
    
    def start_game(self):
        # Clear all elements
        self.clear_canvas()
        self.in_menu = False
        
        # Reset game state
        self.snake = Snake(self.canvas)
        self.snake.draw()
        
        self.obstacles = Obstacle(self.canvas)
        self.obstacles.generate(self.snake.body, random.randint(5, MAX_OBSTACLES))
        
        self.food = Food(self.canvas)
        self.food.place_food(self.snake.body, self.obstacles.positions)
        
        self.is_running = True
        self.game_speed = INITIAL_SPEED
        self.start_time = time.time()
        
        # Start game loop
        self.update()
    
    def update(self):
        if self.is_running:
            # Move the snake
            new_head = self.snake.move()
            
            # Check for collisions with walls, self, or obstacles
            if self.snake.check_collision(new_head, self.obstacles.positions):
                self.game_over("Collision detected!")
                return
            
            # Check for food consumption
            if new_head == self.food.position:
                # Handle different food effects
                if self.food.type == 1:  # Red food: +1 length
                    self.snake.grow(1)
                elif self.food.type == 2:  # Yellow food: +2 length
                    self.snake.grow(2)
                elif self.food.type == 3:  # Blue food: increase speed
                    self.game_speed = max(50, self.game_speed - 20)
                elif self.food.type == 4:  # Purple food: decrease speed
                    self.game_speed = min(200, self.game_speed + 20)
                    
                # Place new food
                self.food.place_food(self.snake.body, self.obstacles.positions)
            
            # Calculate game time
            self.game_time = time.time() - self.start_time
            
            # Dynamic speed increase based on time (every 20 seconds, get 5% faster)
            time_factor = 1 + int(self.game_time / 20) * 0.05
            current_speed = int(self.game_speed / time_factor)
            
            # Continue game loop
            self.root.after(current_speed, self.update)
    
    def game_over(self, reason):
        self.is_running = False
        self.show_message(
            f"Game Over: {reason}",
            f"Snake Length: {len(self.snake.body)}, Time: {round(self.game_time, 1)} seconds",
            "Press SPACE to restart or M for menu"
        )
        # Bind 'M' key to go back to menu after game over
        self.root.bind("m", lambda event: self.show_menu())
        self.root.bind("M", lambda event: self.show_menu())
    
    def show_message(self, *lines):
        # Clear old messages
        self.canvas.delete("message")
        
        y_position = HEIGHT // 2 - (len(lines) * 15)
        for line in lines:
            self.canvas.create_text(
                WIDTH // 2, y_position,
                text=line,
                fill=TEXT_COLOR,
                font=("Helvetica", 14),
                tags="message"
            )
            y_position += 30

if __name__ == "__main__":
    root = tk.Tk()
    game = Game(root)
    root.mainloop()