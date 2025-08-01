# CodeCrafter Backend - Multi-Playground Support

A Spring Boot backend application that provides cloud-based development environments similar to Killer Koda, supporting multiple playground types including Ubuntu, Kubernetes, Docker, Python, Node.js, Java, Go, Rust, PHP, and Ruby.

## Features

### 🚀 Multi-Playground Support
- **Ubuntu**: Ubuntu 22.04 LTS with development tools
- **Kubernetes**: Kubernetes cluster with kubectl and helm
- **Docker**: Docker environment with docker-compose
- **Python**: Python development environment with pip and virtualenv
- **Node.js**: Node.js environment with npm and yarn
- **Java**: Java development environment with Maven and Gradle
- **Go**: Go development environment with Go modules
- **Rust**: Rust development environment with Cargo
- **PHP**: PHP development environment with Composer
- **Ruby**: Ruby development environment with Bundler

### 🔧 Core Features
- **JWT Authentication**: Secure user authentication and authorization
- **AWS EC2 Integration**: Dynamic instance provisioning
- **WebSocket Support**: Real-time terminal access via ttyd
- **Auto-cleanup**: Automatic instance shutdown after inactivity
- **Role-based Access**: User, Mentor, and Admin roles
- **Instance Management**: Start, stop, and terminate instances
- **Playground Configuration**: Database-driven playground configurations

## Architecture

### Database Schema

#### Users
- User authentication and authorization
- Role-based access control (USER, MENTOR, ADMIN)

#### EC2 Instances
- Instance tracking and management
- Playground type association
- State management (PENDING, RUNNING, STOPPING, STOPPED, TERMINATED, ERROR)

#### Playground Configurations
- Playground-specific settings
- AMI IDs, instance types, user data scripts
- Resource limits and timeouts

### API Endpoints

#### Authentication
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `GET /api/auth/me` - Get current user info

#### Playground Management
- `GET /api/playgrounds` - Get available playgrounds
- `POST /api/ec2/start` - Start a playground instance
- `POST /api/ec2/stop` - Stop an instance
- `GET /api/ec2/status/{instanceId}` - Get instance status
- `GET /api/user/instances` - Get user's instances
- `GET /api/admin/instances` - Get all instances (Admin only)
- `POST /api/admin/instances/{instanceId}/terminate` - Terminate instance (Admin only)

## Setup and Configuration

### Prerequisites
- Java 21+
- Maven 3.6+
- MySQL 8.0+
- AWS Account with EC2 access

### Environment Configuration

1. **Database Setup**
```sql
CREATE DATABASE codecrafter;
```

2. **AWS Configuration**
   - Create EC2 key pair
   - Create security group with SSH access
   - Configure IAM roles for EC2 access

3. **Application Properties**
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/codecrafter
spring.datasource.username=your_username
spring.datasource.password=your_password

# AWS
aws.region=us-east-1
aws.ec2.key-name=your-key-pair
aws.ec2.security-group=codecrafter-sg

# JWT
app.jwt.secret=your_jwt_secret_key
app.jwt.expiration=86400000
```

### Running the Application

1. **Clone and Build**
```bash
git clone <repository-url>
cd backend
./mvnw clean install
```

2. **Start the Application**
```bash
./mvnw spring-boot:run
```

3. **Access the API**
   - Base URL: `http://localhost:8080`
   - API Documentation: Available at `/api/playgrounds`

## API Usage Examples

### 1. Register a User
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "developer",
    "email": "dev@example.com",
    "password": "password123"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "developer",
    "password": "password123"
  }'
```

### 3. Get Available Playgrounds
```bash
curl -X GET http://localhost:8080/api/playgrounds \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 4. Start a Python Playground
```bash
curl -X POST http://localhost:8080/api/ec2/start \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "playgroundType": "PYTHON"
  }'
```

### 5. Get Instance Status
```bash
curl -X GET http://localhost:8080/api/ec2/status/INSTANCE_ID \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Playground Types and Configurations

### Ubuntu Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.micro
- **Tools**: git, curl, wget, vim, nano, htop
- **Terminal**: ttyd on port 7681

### Kubernetes Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.medium
- **Tools**: kubectl, minikube, helm, docker
- **Features**: Local Kubernetes cluster with minikube

### Docker Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.small
- **Tools**: Docker, docker-compose
- **Features**: Container development environment

### Python Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.micro
- **Tools**: Python 3, pip, virtualenv, jupyter
- **Features**: Python development with virtual environments

### Node.js Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.micro
- **Tools**: Node.js 18, npm, yarn
- **Features**: JavaScript/TypeScript development

### Java Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.small
- **Tools**: OpenJDK 17, Maven, Gradle
- **Features**: Java development with build tools

### Go Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.micro
- **Tools**: Go 1.21, Go modules
- **Features**: Go development environment

### Rust Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.small
- **Tools**: Rust, Cargo
- **Features**: Rust development with Cargo

### PHP Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.micro
- **Tools**: PHP, Composer
- **Features**: PHP development with Composer

### Ruby Playground
- **AMI**: Ubuntu 22.04 LTS
- **Instance Type**: t3.micro
- **Tools**: Ruby, Bundler
- **Features**: Ruby development with Bundler

## Security Features

- **JWT Authentication**: Secure token-based authentication
- **Role-based Authorization**: Different access levels for users, mentors, and admins
- **Instance Isolation**: Each user's instances are isolated
- **Resource Limits**: Configurable limits per playground type
- **Auto-cleanup**: Automatic shutdown to prevent resource waste

## Monitoring and Maintenance

### Auto-cleanup Service
- Monitors instance activity
- Automatically shuts down idle instances
- Configurable timeout periods per playground type

### Instance Management
- Track instance states
- Monitor resource usage
- Admin controls for instance management

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions, please open an issue in the GitHub repository. 