# Publicación manual de la rama EFT

Verifica la fecha y hora oficiales de AVA, firma el APK académico y revisa la matriz antes de publicar. El paquete Git contiene las ramas `main`, `development` y `eft-final` con su historial.

Desde la carpeta donde descargaste `MuseoDeLosMuseos_EFT_Git.bundle`, abre PowerShell.

```powershell
git clone --branch eft-final ./MuseoDeLosMuseos_EFT_Git.bundle ./MuseoDeLosMuseos_EFT
Set-Location ./MuseoDeLosMuseos_EFT
git branch development origin/development
git remote set-url origin https://github.com/simonsojeda/Museo-de-los-Museo-MVP.git
git fetch origin
git status --short --branch
git log --oneline origin/main..eft-final
git diff --stat origin/main...eft-final
```

Cuando apruebes los cambios, publica ambas ramas de trabajo.

```powershell
git push -u origin development
git push -u origin eft-final
```

En GitHub abre **Pull requests → New pull request**, selecciona base **main** y compare **eft-final**, revisa los archivos y pega el texto de [la propuesta de PR](PROPUESTA_PR_EFT.md). Conserva las ramas existentes. La fusión a `main` la realiza Simon manualmente cuando apruebe la entrega. Los comandos de publicación deben ejecutarse dentro del plazo oficial.
