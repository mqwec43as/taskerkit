<div align="center">
<h4><b>The codes in this repo were written with the assistance of AI tools.</b></h4>


&nbsp;
# Tasker Kit
Project to help using android automation app **[Tasker](https://play.google.com/store/apps/details?id=net.dinglisch.android.taskerm)**.

[![Downloads](https://img.shields.io/github/downloads/mqwec43as/taskerkit/total?label=downloads&labelColor=27303D&color=0D1117&logo=github&logoColor=FFFFFF&&style=for-the-badge)](https://github.com/mqwec43as/taskerkit/releases/latest/download/taskerkit.zip)
[![Stable](https://img.shields.io/github/v/release/mqwec43as/taskerkit?sort=date&display_name=tag&style=for-the-badge&label=stable
)](https://github.com/mqwec43as/taskerkit/releases/latest)
[![Beta](https://img.shields.io/github/v/release/mqwec43as/taskerkit?include_prereleases&sort=semver&display_name=tag&style=for-the-badge&label=beta
)](https://github.com/mqwec43as/taskerkit/releases)<p>
[![Tasker](https://img.shields.io/badge/Tasker-v6.8-ffdbcc?style=for-the-badge&labelColor=e65100)](https://play.google.com/store/apps/details?id=net.dinglisch.android.taskerm)
</div>

&nbsp;

# What does this project do?
1. Save variables for any task.
2. Recall saved variables for any task.
3. Simulate task.
4. Evaluate Tasker syntax with saved variables.
5. Update taskernet regularly.

&nbsp;

# Requirements
1. **Tasker v6.8.0**
2. **Accessibility service**, used to
   1. Retrieve text and set text to text field.
   2. Add Java code format quickly.
3. **`WRITE_SECURE_SETTINGS` permission** and **Get Screen Info** action, they are used to.
   1. Read the current task.
   2. Read the current screen activity.
4. **Network Connection**, used to.
   1. Download necessary files during import or update.
   2. Checking monitored taskernets update.

&nbsp;

# How to download
   1. Download the project file `taskerkit.prj.xml` and `taskerkit.zip` from release.
   2. Create a folder somewhere, e.g `/storage/emulated/0/Tasker/taskerkit`.
   3. Unzip the zip file to the target folder.
   4. Open Tasker and import the project. 
   5. If it's not asked, open the project variable.
      1. Click the project at the bottom.
      2. Click properties.
      3. On the %taskerkit_directory, Click the magnifier icon 🔎.
   6. Run `Initiate Tasker Kit` task.

&nbsp;

# How to use

## Setup
1. Launch Show Kit Overlay task. 
2. Open a task and add a new Java code action as first action. `if (taskerKit != void) taskerKit.log();` 
   1. Or long press the book icon on the overlay.
3. This will log the variables when the task is not ran manually.
4. It will recall the latest log vars in the first action if it's ran manually.



https://github.com/user-attachments/assets/1776c695-4b74-4ed1-894e-99fb0a1535f9



&nbsp;

## Recall variables manually
We can also recall other logs as well by

1. Running the task with step button.
2. It will change the layout, and long press the new bookmark icon.
3. Chose the log. 
4. We can fill multiple of them as well.
5. Continue.



https://github.com/user-attachments/assets/a1207a92-5642-43cd-afd4-df7f481e154e



&nbsp;

## Always show live menu
The menu can be made to always show up as well by

1. Tap the book icon on MacroEdit view.
2. Click the menu.
3. Check out always show live helper and save.



https://github.com/user-attachments/assets/dfe995ef-c6d2-43fa-b74d-0e88282296e2



&nbsp;

## View saved variables
1. Tap the label icon
2. Long tap to view existing logs for given task
3. Tap to var to copy the name, long press to copy the value.
   1. If it's json, it will open the possible paths. Tap to copy the path.

If a text field has the focus, it will append to the text field instead of copying.



https://github.com/user-attachments/assets/afb370d3-87ef-4d66-90ad-e4f6218eb8a0



&nbsp;

## View the editor. 
- In Action Edit, long press the label icon.
- Outside the action edit and macro edit, long press the label icon.

If a text field has the focus, it will set the changes after closing.



https://github.com/user-attachments/assets/61c6c784-1d91-4b72-a5c0-eb614f05daf5



&nbsp;

# Credits: 

1. Tasker action, event, and state ID mappings were extracted and adapted from Map-Tasker by mctinker. [link](https://raw.githubusercontent.com/mctinker/Map-Tasker/refs/heads/Master/maptasker/assets/json/task_all_actions.json).

