/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        background: '#0B0B0D',
        cards: '#1B1B1F',
        primary: '#E63946',
        'primary-hover': '#D62839',
        available: '#35353D',
        'available-hover': '#5B5A66',
        locked: '#D97706',
        booked: '#1B1B1F',
        'muted-border': '#5B5A66',
        'primary-text': '#EFEFF5',
        'secondary-text': '#918F9E',
        highlights: '#C4C2CF',
      },
    },
  },
  plugins: [],
}
