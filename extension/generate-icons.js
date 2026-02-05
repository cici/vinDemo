const fs = require('fs');
const { createCanvas } = require('canvas');

// Icon sizes to generate
const sizes = [16, 48, 128];

// Color scheme - blue for trust/security
const bgColor = '#4a90e2';
const textColor = '#ffffff';

sizes.forEach(size => {
  const canvas = createCanvas(size, size);
  const ctx = canvas.getContext('2d');
  
  // Draw background with rounded corners
  ctx.fillStyle = bgColor;
  const cornerRadius = size * 0.15;
  
  ctx.beginPath();
  ctx.moveTo(cornerRadius, 0);
  ctx.lineTo(size - cornerRadius, 0);
  ctx.quadraticCurveTo(size, 0, size, cornerRadius);
  ctx.lineTo(size, size - cornerRadius);
  ctx.quadraticCurveTo(size, size, size - cornerRadius, size);
  ctx.lineTo(cornerRadius, size);
  ctx.quadraticCurveTo(0, size, 0, size - cornerRadius);
  ctx.lineTo(0, cornerRadius);
  ctx.quadraticCurveTo(0, 0, cornerRadius, 0);
  ctx.closePath();
  ctx.fill();
  
  // Draw shield icon (simplified)
  ctx.fillStyle = textColor;
  ctx.strokeStyle = textColor;
  ctx.lineWidth = size * 0.08;
  
  const centerX = size / 2;
  const centerY = size / 2;
  const shieldWidth = size * 0.5;
  const shieldHeight = size * 0.6;
  
  // Shield path
  ctx.beginPath();
  ctx.moveTo(centerX, centerY - shieldHeight / 2);
  ctx.lineTo(centerX + shieldWidth / 2, centerY - shieldHeight / 3);
  ctx.lineTo(centerX + shieldWidth / 2, centerY + shieldHeight / 4);
  ctx.quadraticCurveTo(centerX + shieldWidth / 2, centerY + shieldHeight / 2, centerX, centerY + shieldHeight / 2);
  ctx.quadraticCurveTo(centerX - shieldWidth / 2, centerY + shieldHeight / 2, centerX - shieldWidth / 2, centerY + shieldHeight / 4);
  ctx.lineTo(centerX - shieldWidth / 2, centerY - shieldHeight / 3);
  ctx.closePath();
  ctx.fill();
  
  // Add checkmark inside shield
  ctx.strokeStyle = bgColor;
  ctx.lineWidth = size * 0.1;
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';
  
  const checkSize = size * 0.25;
  ctx.beginPath();
  ctx.moveTo(centerX - checkSize / 2, centerY);
  ctx.lineTo(centerX - checkSize / 6, centerY + checkSize / 2);
  ctx.lineTo(centerX + checkSize / 2, centerY - checkSize / 3);
  ctx.stroke();
  
  // Save PNG
  const buffer = canvas.toBuffer('image/png');
  fs.writeFileSync(`extension/icon${size}.png`, buffer);
  console.log(`Created icon${size}.png`);
});

console.log('All icons generated successfully!');
