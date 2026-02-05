#!/usr/bin/env python3
import struct
import zlib

def create_png(width, height, bg_color):
    """Create a PNG file with a solid color background and simple design"""
    
    # PNG signature
    png_signature = b'\x89PNG\r\n\x1a\n'
    
    # Create IHDR chunk (image header)
    def make_chunk(chunk_type, data):
        chunk_data = chunk_type + data
        crc = zlib.crc32(chunk_data) & 0xffffffff
        return struct.pack('>I', len(data)) + chunk_data + struct.pack('>I', crc)
    
    ihdr_data = struct.pack('>IIBBBBB', width, height, 8, 2, 0, 0, 0)
    ihdr_chunk = make_chunk(b'IHDR', ihdr_data)
    
    # Create image data (RGBA)
    raw_data = bytearray()
    bg_r, bg_g, bg_b = bg_color
    
    # Calculate dimensions for shield
    center_x = width // 2
    center_y = height // 2
    shield_width = int(width * 0.5)
    shield_height = int(height * 0.6)
    
    for y in range(height):
        raw_data.append(0)  # Filter type
        for x in range(width):
            # Determine if pixel is part of shield icon
            dx = abs(x - center_x)
            dy = y - center_y
            
            # Simple shield shape (diamond-ish)
            in_shield = (
                dx < shield_width // 2 and
                dy > -shield_height // 2 and
                dy < shield_height // 2 and
                (dx + abs(dy * 0.8)) < shield_width // 2 + shield_height // 3
            )
            
            if in_shield:
                # White shield
                raw_data.extend([255, 255, 255, 255])
            else:
                # Blue background
                raw_data.extend([bg_r, bg_g, bg_b, 255])
    
    # Compress the image data
    compressed_data = zlib.compress(bytes(raw_data), 9)
    idat_chunk = make_chunk(b'IDAT', compressed_data)
    
    # Create IEND chunk
    iend_chunk = make_chunk(b'IEND', b'')
    
    # Combine all chunks
    png_data = png_signature + ihdr_chunk + idat_chunk + iend_chunk
    
    return png_data

# Create icons
sizes = [16, 48, 128]
bg_color = (74, 144, 226)  # Blue color #4a90e2

for size in sizes:
    png_data = create_png(size, size, bg_color)
    filename = f'icon{size}.png'
    with open(filename, 'wb') as f:
        f.write(png_data)
    print(f'Created {filename} ({size}x{size})')

print('\nAll icons generated successfully!')
