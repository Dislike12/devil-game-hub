/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        void: '#08080E',
        surface: '#12121D',
        surfaceLight: '#1B1B2A',
        edge: '#2E2E48',
        purple: '#A855F7',
        purpleGlow: '#C084FC',
        cyan: '#00F0FF',
        blue: '#38BDF8',
        pink: '#FF007F',
        red: '#FF2A6D',
        green: '#00FF66',
        amber: '#FFB800',
        secondary: '#94A3B8',
        muted: '#64748B',
      },
      fontFamily: {
        sans: ['Inter', 'Segoe UI', 'Roboto', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        neon: '0 0 24px rgba(168,85,247,0.35)',
        cyanGlow: '0 0 22px rgba(0,240,255,0.35)',
      },
      keyframes: {
        floaty: {
          '0%,100%': { transform: 'translateY(0)' },
          '50%': { transform: 'translateY(-8px)' },
        },
        pulseGlow: {
          '0%,100%': { opacity: '0.5' },
          '50%': { opacity: '1' },
        },
      },
      animation: {
        floaty: 'floaty 4s ease-in-out infinite',
        pulseGlow: 'pulseGlow 2.4s ease-in-out infinite',
      },
    },
  },
  plugins: [],
};
