# LIMS Frontend Deployment Guide

## Production Build

### Create Production Build
```bash
npm run build
```

This creates an optimized production build in the `build/` directory with:
- Minified JavaScript and CSS
- Optimized images
- Service worker for offline support
- Production React build

## Deployment Options

### Option 1: Docker Deployment (Recommended)

#### Build Docker Image
```bash
docker build -t lims-frontend:latest .
```

#### Run Container
```bash
docker run -d \
  --name lims-frontend \
  -p 80:80 \
  -e REACT_APP_API_URL=https://api.yourdomain.com/api \
  lims-frontend:latest
```

#### Docker Compose
```yaml
version: '3.8'

services:
  frontend:
    build: .
    ports:
      - "80:80"
    environment:
      - REACT_APP_API_URL=https://api.yourdomain.com/api
    restart: unless-stopped
```

### Option 2: Static Hosting

#### Netlify
1. Install Netlify CLI:
   ```bash
   npm install -g netlify-cli
   ```

2. Deploy:
   ```bash
   npm run build
   netlify deploy --prod --dir=build
   ```

3. Configure redirects (create `public/_redirects`):
   ```
   /*    /index.html   200
   ```

#### Vercel
1. Install Vercel CLI:
   ```bash
   npm install -g vercel
   ```

2. Deploy:
   ```bash
   vercel --prod
   ```

#### AWS S3 + CloudFront
1. Build the application:
   ```bash
   npm run build
   ```

2. Create S3 bucket and enable static hosting

3. Upload build files:
   ```bash
   aws s3 sync build/ s3://your-bucket-name
   ```

4. Configure CloudFront distribution
5. Add SPA redirect rules

### Option 3: Traditional Web Server

#### Nginx Configuration
```nginx
server {
    listen 80;
    server_name yourdomain.com;
    root /var/www/lims-frontend;
    index index.html;

    # SPA routing
    location / {
        try_files $uri $uri/ /index.html;
    }

    # API proxy (optional)
    location /api {
        proxy_pass http://backend:8000;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_cache_bypass $http_upgrade;
    }

    # Static files caching
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg)$ {
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

Deploy steps:
```bash
# Build
npm run build

# Copy to server
scp -r build/* user@server:/var/www/lims-frontend/

# Restart Nginx
ssh user@server "sudo systemctl restart nginx"
```

#### Apache Configuration
Create `.htaccess` in the build directory:
```apache
<IfModule mod_rewrite.c>
  RewriteEngine On
  RewriteBase /
  RewriteRule ^index\.html$ - [L]
  RewriteCond %{REQUEST_FILENAME} !-f
  RewriteCond %{REQUEST_FILENAME} !-d
  RewriteRule . /index.html [L]
</IfModule>
```

## Environment Variables

### Production Environment Variables
Create `.env.production`:
```bash
REACT_APP_API_URL=https://api.yourdomain.com/api
REACT_APP_NAME=LIMS System
```

### Build-time vs Runtime
Note: React environment variables are embedded at **build time**, not runtime.

For runtime configuration, consider:
1. Using a `config.js` served from your backend
2. Using server-side configuration injection
3. Building separate images for each environment

## SSL/HTTPS Configuration

### Let's Encrypt with Nginx
```bash
# Install Certbot
sudo apt-get install certbot python3-certbot-nginx

# Obtain certificate
sudo certbot --nginx -d yourdomain.com

# Auto-renewal
sudo certbot renew --dry-run
```

### SSL Configuration
```nginx
server {
    listen 443 ssl http2;
    server_name yourdomain.com;

    ssl_certificate /etc/letsencrypt/live/yourdomain.com/fullchain.pem;
    ssl_certificate_key /etc/letsencrypt/live/yourdomain.com/privkey.pem;

    # SSL configuration
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;

    # ... rest of configuration
}

# Redirect HTTP to HTTPS
server {
    listen 80;
    server_name yourdomain.com;
    return 301 https://$server_name$request_uri;
}
```

## Performance Optimization

### Pre-deployment Checklist
- [ ] Run `npm run build` for production build
- [ ] Enable gzip/brotli compression
- [ ] Configure CDN for static assets
- [ ] Set proper cache headers
- [ ] Enable HTTP/2
- [ ] Minimize bundle size
- [ ] Add service worker for offline support
- [ ] Configure CSP headers

### Bundle Analysis
```bash
# Install bundle analyzer
npm install --save-dev webpack-bundle-analyzer

# Analyze bundle
npm run build -- --stats
npx webpack-bundle-analyzer build/bundle-stats.json
```

### Performance Tips
1. Enable compression (gzip/brotli)
2. Use CDN for static assets
3. Implement code splitting
4. Lazy load routes
5. Optimize images
6. Cache API responses
7. Use service workers

## Monitoring & Logging

### Error Tracking
Integrate services like:
- Sentry
- LogRocket
- Datadog

Example Sentry integration:
```javascript
import * as Sentry from "@sentry/react";

Sentry.init({
  dsn: "your-sentry-dsn",
  environment: process.env.NODE_ENV,
});
```

### Analytics
Add Google Analytics or similar:
```javascript
// In index.html
<script async src="https://www.googletagmanager.com/gtag/js?id=GA_MEASUREMENT_ID"></script>
```

## Security Best Practices

### Content Security Policy
Add to nginx/apache configuration:
```nginx
add_header Content-Security-Policy "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data: https:; font-src 'self' data:; connect-src 'self' https://api.yourdomain.com;";
```

### Security Headers
```nginx
add_header X-Frame-Options "SAMEORIGIN" always;
add_header X-Content-Type-Options "nosniff" always;
add_header X-XSS-Protection "1; mode=block" always;
add_header Referrer-Policy "no-referrer-when-downgrade" always;
```

### Environment Security
- Never commit `.env` files
- Use secrets management (AWS Secrets Manager, Vault)
- Rotate JWT secrets regularly
- Implement rate limiting
- Use HTTPS only
- Keep dependencies updated

## CI/CD Pipeline

### GitHub Actions Example
```yaml
name: Deploy Frontend

on:
  push:
    branches: [ main ]

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest

    steps:
    - uses: actions/checkout@v2

    - name: Setup Node.js
      uses: actions/setup-node@v2
      with:
        node-version: '18'

    - name: Install dependencies
      run: npm ci

    - name: Build
      run: npm run build
      env:
        REACT_APP_API_URL: ${{ secrets.API_URL }}

    - name: Deploy to S3
      run: aws s3 sync build/ s3://your-bucket
      env:
        AWS_ACCESS_KEY_ID: ${{ secrets.AWS_ACCESS_KEY_ID }}
        AWS_SECRET_ACCESS_KEY: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
```

## Rollback Strategy

### Docker Rollback
```bash
# Tag versions
docker tag lims-frontend:latest lims-frontend:v1.0.0

# Rollback
docker stop lims-frontend
docker rm lims-frontend
docker run -d --name lims-frontend lims-frontend:v1.0.0
```

### File-based Rollback
```bash
# Keep previous builds
mv build build-$(date +%Y%m%d-%H%M%S)
npm run build

# Rollback if needed
rm -rf build
mv build-TIMESTAMP build
```

## Health Checks

### Docker Health Check
```dockerfile
HEALTHCHECK --interval=30s --timeout=3s \
  CMD wget --no-verbose --tries=1 --spider http://localhost/ || exit 1
```

### Kubernetes Health Check
```yaml
livenessProbe:
  httpGet:
    path: /
    port: 80
  initialDelaySeconds: 30
  periodSeconds: 10

readinessProbe:
  httpGet:
    path: /
    port: 80
  initialDelaySeconds: 5
  periodSeconds: 5
```

## Troubleshooting

### Build Fails
- Clear npm cache: `npm cache clean --force`
- Delete node_modules: `rm -rf node_modules && npm install`
- Check Node.js version: `node --version`

### Blank Page After Deployment
- Check browser console for errors
- Verify API URL is correct
- Check nginx/apache configuration
- Verify all static files are uploaded
- Check for CORS issues

### API Connection Issues
- Verify REACT_APP_API_URL is correct
- Check CORS headers on backend
- Verify SSL certificates
- Check firewall rules

## Post-Deployment Verification

1. Check homepage loads
2. Test login functionality
3. Verify all routes work
4. Test API connectivity
5. Check browser console for errors
6. Verify SSL certificate
7. Test on multiple devices
8. Check loading performance
9. Verify security headers
10. Test user workflows

## Maintenance

### Regular Tasks
- Update dependencies monthly
- Review security advisories
- Monitor error logs
- Check performance metrics
- Backup configuration
- Test disaster recovery
- Review access logs
- Update SSL certificates

### Dependency Updates
```bash
# Check outdated packages
npm outdated

# Update packages
npm update

# Update major versions carefully
npm install package@latest
```

## Support

For deployment issues:
1. Check logs (nginx/apache error logs)
2. Verify environment variables
3. Test API connectivity
4. Check browser developer tools
5. Review security/firewall settings

---

For development setup, see [README.md](./README.md)
For quick start, see [QUICKSTART.md](./QUICKSTART.md)
