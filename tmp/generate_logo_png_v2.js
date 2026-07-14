const fs = require('fs');
const path = require('path');
const sharp = require('sharp');

// Ensure directories exist
fs.mkdirSync('./app/src/main/res/drawable', { recursive: true });
fs.mkdirSync('./public/assets', { recursive: true });

// SVG content with exact colors: #5B5F62 (Gray) and #F7941D (Orange)
const svgContent = `<?xml version="1.0" encoding="utf-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="600" height="220" viewBox="40 20 540 200">
    <defs>
        <!-- Drop Shadow Filter for premium elevation -->
        <filter id="shadow" x="-10%" y="-10%" width="130%" height="130%">
            <feDropShadow dx="2" dy="3" stdDeviation="0.5" flood-color="#111827" flood-opacity="0.3"/>
        </filter>
    </defs>

    <!-- SG MONOGRAM ICON GROUP WITH SHADOW -->
    <g filter="url(#shadow)">
        <!-- White letter S with clean dark stroke -->
        <path
            fill="#FFFFFF"
            stroke="#111827"
            stroke-width="8"
            stroke-linejoin="round"
            d="M 125,50 C 90,50 65,65 65,90 C 65,135 135,115 135,145 C 135,160 115,170 95,170 C 80,170 70,165 62,158 L 50,172 C 62,185 80,190 100,190 C 135,190 155,172 155,145 C 155,100 85,120 85,90 C 85,75 105,68 122,68 C 135,68 145,71 152,78 L 162,64 C 152,54 138,50 125,50 Z" />

        <!-- White letter G with clean dark stroke -->
        <path
            fill="#FFFFFF"
            stroke="#111827"
            stroke-width="8"
            stroke-linejoin="round"
            d="M 215,95 C 203,75 180,65 155,65 C 115,65 80,95 80,135 C 80,175 115,205 155,205 C 190,205 210,185 215,155 L 165,155 L 165,135 L 235,135 L 235,150 C 235,195 200,225 155,225 C 100,225 60,185 60,135 C 60,85 100,45 155,45 C 190,45 222,65 235,90 Z" />

        <!-- Orange arc forming the top header decoration of G -->
        <path
            fill="#F7941D"
            stroke="#111827"
            stroke-width="6"
            stroke-linejoin="round"
            d="M 135,65 C 150,42 185,35 215,48 C 228,54 238,65 244,75 L 260,65 C 252,50 238,36 220,28 C 180,10 135,20 115,55 Z" />

        <!-- Orange loop transition arrow pointing up in the middle -->
        <path
            fill="#F7941D"
            stroke="#111827"
            stroke-width="6"
            stroke-linejoin="round"
            d="M 135,145 L 150,115 L 165,145 L 155,140 L 155,175 L 145,175 L 145,140 Z" />

        <!-- Orange tail arrow at the bottom-left of S -->
        <path
            fill="#F7941D"
            stroke="#111827"
            stroke-width="6"
            stroke-linejoin="round"
            d="M 62,158 L 50,140 L 60,145 L 75,135 L 70,150 Z" />
    </g>

    <!-- "Sat Gelsin" TEXT GROUP WITH SHADOW -->
    <g filter="url(#shadow)">
        <!-- "Sat" in Gray with Clean Dark Outline -->
        <text 
            x="270" 
            y="112" 
            font-family="system-ui, -apple-system, sans-serif" 
            font-weight="900" 
            font-size="72" 
            fill="#5B5F62" 
            stroke="#111827" 
            stroke-width="6" 
            stroke-linejoin="round"
            letter-spacing="-1">Sat</text>

        <!-- "Gelsin" in Vibrant Orange with Clean Dark Outline -->
        <text 
            x="265" 
            y="184" 
            font-family="system-ui, -apple-system, sans-serif" 
            font-weight="900" 
            font-size="72" 
            fill="#F7941D" 
            stroke="#111827" 
            stroke-width="6" 
            stroke-linejoin="round"
            letter-spacing="-1">Gelsin</text>
    </g>
</svg>
`;

fs.writeFileSync('./tmp/satgelsinlogo_v2.svg', svgContent);

// Render to multiple target paths
const targets = [
  './app/src/main/res/drawable/satgelsinlogo.png',
  './public/assets/satgelsinlogov2.png'
];

Promise.all(
  targets.map(targetPath => {
    return sharp('./tmp/satgelsinlogo_v2.svg')
      .png()
      .toFile(targetPath)
      .then(() => {
        console.log(`PNG successfully created at ${targetPath}`);
      });
  })
).catch(err => {
  console.error('Error rendering SVG to PNG:', err);
});
