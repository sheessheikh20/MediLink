# Contributing to MediLink

Thank you for your interest in contributing to **MediLink**!

## 1. Development Workflow

1. Fork or clone the repository.
2. Create a feature branch (`git checkout -b feature/my-feature`).
3. Ensure backend compiles cleanly (`mvn clean compile`) and unit tests pass (`mvn test`).
4. Ensure frontend builds cleanly (`npm run build`).
5. Commit your changes following conventional commits (`feat:`, `fix:`, `docs:`).
6. Submit a Pull Request targeting `main`.

---

## 2. Code Standards

- **Backend:** Follow Java standard conventions, maintain REST route versioning under `/api/v1/`, use DTOs for all request/response objects, and return `ApiResponse<T>`.
- **Frontend:** Follow React + TypeScript functional component standards, use Tailwind CSS utility classes, and enforce strict type definitions.
