import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import { fileURLToPath, URL } from 'node:url';
export default defineConfig({
    plugins: [vue()],
    resolve: {
        alias: { '@': fileURLToPath(new URL('./src', import.meta.url)) }
    },
    server: {
        port: 5173,
        proxy: {
            '/api': {
                target: 'http://localhost:8080',
                changeOrigin: true
            },
            // 图片是以绝对路径 "/uploads/xxx" 返回的（后端静态资源），
            // 需要在开发环境也把它代理到后端，否则会被转到 Vite 自己的 /uploads 而 404。
            '/uploads': {
                target: 'http://localhost:8080',
                changeOrigin: true
            }
        }
    }
});
