/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        forest: {
          50: '#f2f7f4',
          100: '#e0ebe5',
          200: '#c3d7cd',
          300: '#9abbaa',
          400: '#6f9a84',
          500: '#4f7d67',
          600: '#3d6452',
          700: '#2f4f3f',
          800: '#284136',
          900: '#22362d',
        },
        sage: {
          50: '#f6f7f4',
          100: '#e8ebe3',
          200: '#d4dbc9',
          300: '#b5c2a3',
        },
        earth: '#8b6f4e',
        charcoal: '#1f2a24',
        offwhite: '#fafaf7',
      },
      fontFamily: {
        sans: ['DM Sans', 'system-ui', 'sans-serif'],
        serif: ['Playfair Display', 'Georgia', 'serif'],
      },
      boxShadow: {
        soft: '0 8px 30px rgba(47, 79, 63, 0.08)',
      }
    },
  },
  plugins: [],
}
