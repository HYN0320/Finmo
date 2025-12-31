/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: { 
       primary: "#10B981",
       primaryDark: "#059669", 
       grayBg: "#F8FAFC", 



    },
  },
  plugins: [],
}