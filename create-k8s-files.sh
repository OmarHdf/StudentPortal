#!/bin/bash
# Script pour créer tous les fichiers Kubernetes pour StudentPortal

BASE_DIR="$HOME/StudentPortal/student-portal-k8s"

mkdir -p "$BASE_DIR"

# 1️⃣ Secret MySQL
cat > "$BASE_DIR/db-secret.yaml" <<EOL
apiVersion: v1
kind: Secret
metadata:
  name: mysql-secret
type: Opaque
data:
  MYSQL_ROOT_PASSWORD: cm9vdHBhc3M=        # rootpass
  MYSQL_USER: c3R1ZGVudF91c2Vy             # student_user
  MYSQL_PASSWORD: c3R1ZGVudF9wYXNz         # student_pass
  MYSQL_DATABASE: c3R1ZGVudF9wb3J0YWxfZGI  # student_portal_db
EOL

# 2️⃣ Déploiement MySQL
cat > "$BASE_DIR/db-deployment.yaml" <<EOL
apiVersion: apps/v1
kind: Deployment
metadata:
  name: student-db
spec:
  replicas: 1
  selector:
    matchLabels:
      app: student-db
  template:
    metadata:
      labels:
        app: student-db
    spec:
      containers:
      - name: mysql
        image: mysql:8.0
        env:
        - name: MYSQL_ROOT_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: MYSQL_ROOT_PASSWORD
        - name: MYSQL_USER
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: MYSQL_USER
        - name: MYSQL_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: MYSQL_PASSWORD
        - name: MYSQL_DATABASE
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: MYSQL_DATABASE
        ports:
        - containerPort: 3306
        volumeMounts:
        - name: mysql-data
          mountPath: /var/lib/mysql
      volumes:
      - name: mysql-data
        emptyDir: {}
EOL

# 3️⃣ Service MySQL
cat > "$BASE_DIR/db-service.yaml" <<EOL
apiVersion: v1
kind: Service
metadata:
  name: student-db
spec:
  selector:
    app: student-db
  ports:
    - port: 3306
      targetPort: 3306
  clusterIP: None
EOL

# 4️⃣ Backend Deployment
cat > "$BASE_DIR/backend-deployment.yaml" <<EOL
apiVersion: apps/v1
kind: Deployment
metadata:
  name: student-backend
spec:
  replicas: 2
  selector:
    matchLabels:
      app: student-backend
  template:
    metadata:
      labels:
        app: student-backend
    spec:
      containers:
      - name: backend
        image: omarelhedfi/student-portal:backend
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          value: jdbc:mysql://student-db:3306/student_portal_db?useSSL=false&allowPublicKeyRetrieval=true
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: MYSQL_USER
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: mysql-secret
              key: MYSQL_PASSWORD
EOL

# 5️⃣ Backend Service
cat > "$BASE_DIR/backend-service.yaml" <<EOL
apiVersion: v1
kind: Service
metadata:
  name: student-backend
spec:
  selector:
    app: student-backend
  ports:
    - port: 8080
      targetPort: 8080
  type: ClusterIP
EOL

# 6️⃣ Frontend Deployment
cat > "$BASE_DIR/frontend-deployment.yaml" <<EOL
apiVersion: apps/v1
kind: Deployment
metadata:
  name: student-frontend
spec:
  replicas: 2
  selector:
    matchLabels:
      app: student-frontend
  template:
    metadata:
      labels:
        app: student-frontend
    spec:
      containers:
      - name: frontend
        image: omarelhedfi/student-portal:frontend
        ports:
        - containerPort: 80
        env:
        - name: REACT_APP_BACKEND_URL
          value: http://student-backend:8080
EOL

# 7️⃣ Frontend Service
cat > "$BASE_DIR/frontend-service.yaml" <<EOL
apiVersion: v1
kind: Service
metadata:
  name: student-frontend
spec:
  selector:
    app: student-frontend
  ports:
    - port: 80
      targetPort: 80
  type: LoadBalancer
EOL

echo "✅ Tous les fichiers Kubernetes ont été créés dans $BASE_DIR"
