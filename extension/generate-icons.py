#!/usr/bin/env python3
from PIL import Image, ImageDraw
import os

# Icon sizes to generate
sizes = [16, 48, 128]

# Color scheme - blue for trust/security
bg_color = (74, 144, 226)  # #4a90e2
icon_color = (255, 255, 255)  # white

def create_icon(size):
    # Create image with transparent background
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Draw rounded rectangle background
    corner_radius = int(size * 0.15)
    draw.rounded_rectangle(
        [(0, 0), (size - 1, size - 1)],
        radius=corner_radius,
        fill=bg_color
    )
    
    # Draw shield shape
    center_x = size / 2
    center_y = size / 2
    shield_width = size * 0.5
    shield_height = size * 0.6
    
    # Simplified shield as a polygon
    shield_points = [
        (center_x, center_y - shield_height / 2),  # top
        (center_x + shield_width / 2, center_y - shield_height / 3),  # top right
        (center_x + shield_width / 2, center_y + shield_height / 4),  # right
        (center_x, center_y + shield_height / 2),  # bottom point
        (center_x - shield_width / 2, center_y + shield_height / 4),  # left
        (center_x - shield_width / 2, center_y - shield_height / 3),  # top left
    ]
    
    draw.polygon(shield_points, fill=icon_color)
    
    # Draw checkmark inside shield
    check_size = size * 0.25
    line_width = max(2, int(size * 0.1))
    
    check_points = [
        (center_x - check_size / 2, center_y),
        (center_x - check_size / 6, center_y + check_size / 2),
        (center_x + check_size / 2, center_y - check_size / 3),
    ]
    
    draw.line(check_points, fill=bg_color, width=line_width, joint='curve')
    
    # Save PNG
    filename = f'extension/icon{size}.png'
    img.save(filename, 'PNG')
    print(f'Created icon{size}.png')

# Generate all icon sizes
for size in sizes:
    create_icon(size)

print('All icons generated successfully!')
