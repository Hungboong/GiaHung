# Java HTTP Docker

Project nay chay mot HTTP server don gian bang Java va phuc vu trang `index.html` tai route `/`.

## Chay bang Docker

```powershell
docker build -t untitled-java-http .
docker run --rm -p 8080:8080 untitled-java-http
```

Mo `http://localhost:8080`.

## Chay bang Docker Compose

```powershell
docker compose up --build
```

## Day len Docker Hub

Dang nhap:

```powershell
docker login
```

Gan tag image:

```powershell
docker tag untitled-java-http YOUR_DOCKERHUB_USERNAME/untitled-java-http:latest
```

Push image:

```powershell
docker push YOUR_DOCKERHUB_USERNAME/untitled-java-http:latest
```

Neu muon dung ten image khac, thay `untitled-java-http` bang ten mong muon.

## GitHub Actions Deploy

Repository da co workflow tai `.github/workflows/deploy.yml`.

Khi push code len nhanh `main`, GitHub Actions se:

- dang nhap vao Docker Hub
- build image tu `Dockerfile`
- gan tag `latest` va `sha-<commit>`
- push image len Docker Hub ca nhan

Can cau hinh 2 GitHub Secrets trong repository:

- `DOCKER_USERNAME`: ten tai khoan Docker Hub
- `DOCKER_PASSWORD`: access token hoac mat khau Docker Hub

Duong dan tren GitHub:

`Settings` -> `Secrets and variables` -> `Actions` -> `New repository secret`
