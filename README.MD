# Simple Debugger

![License](https://img.shields.io/badge/license-MIT-green)
![Language](https://img.shields.io/badge/language-Java-orange)
![Platform](https://img.shields.io/badge/platform-Eclipse-blue)
![Version](https://img.shields.io/badge/version-2.0.0-blue)
![Eclipse Marketplace](https://img.shields.io/badge/Eclipse%20Marketplace-available-brightgreen)

## Table of Contents

- [Project Description](#project-description)
- [Installation](#installation)
- [Usage](#usage)
- [Future Development](#future-development)
- [Contributing](#contributing)
- [Documentation](#documentation)
- [License](#license)

## Project Description

**Simple Debugger** is a lightweight debugging plugin for the Eclipse IDE that provides an alternative way to inspect and interact with Java applications during debugging.

In addition to the plugin itself, the repository includes a demonstration application called `target_debug`, which can be used to showcase the plugin's functionality.

When launched, the plugin automatically sets a breakpoint at the first line of executable code. It allows the user to:

- define basic startup parameters;
- inspect the state of objects at a breakpoint;
- modify local variable values during debugging;
- change the value of a field within the context of the currently executing method without altering the actual field value in the class;
- view the current call stack;
- inspect console output;
- navigate through nested objects and collections;
- inspect large collections using paginated views;
- cancel the loading of large collections;
- view brief contextual tooltips by hovering over relevant interface elements.

## Usage

After installation, the plugin can be launched from:

**Run → Simple Debugger**

The following steps demonstrate a typical debugging session.

### 1. Configure the Debug Launch

Select the target application and configure the basic parameters required to start the debugging session.

![Debug launch configuration](screenshots/debug-launch-configuration.png)

### 2. Stop at a Breakpoint

When launched, the plugin automatically sets a breakpoint at the first line of executable code. User-defined breakpoints are also supported.

The following screenshot shows the target application stopped at a breakpoint. The displayed information represents the state of the object whose method is currently being executed at that breakpoint.

Brief contextual tooltips provide additional information when hovering the cursor over relevant interface elements.

![Class members at breakpoint](screenshots/class-members-at-breakpoint.png)

### 3. Inspect Objects

The object inspector provides access to the fields and values of objects encountered during debugging.

Users can navigate through object references and inspect nested objects, exploring their structure and contents without leaving the debugging session.

![Tourist object inspection](screenshots/tourist-object-inspection.png)

### 4. Inspect Collections

The plugin supports inspection of Java `Iterable` objects, including lists and sets.

Instead of exposing the internal implementation structures of collection classes, the inspector presents their logical elements.

Large collections can be inspected page by page. Pagination does not require the collection to be sorted, so elements can be accessed in their existing iteration order.

![Nested collection inspection](screenshots/nested-collection-inspection.png)

### 5. Inspect Maps

The Map inspector presents maps as collections of key-value entries rather than exposing their internal implementation structures, such as hash tables, buckets, or tree nodes.

This makes it possible to inspect the actual logical contents of a map regardless of its underlying implementation.

Large maps support pagination, allowing users to navigate through their entries without loading the entire collection into the inspection view at once.

![Large map inspection](screenshots/large-map-inspection.png)

### 6. Monitor and Control Loading

Loading large collections may take time. The plugin displays loading progress and allows the user to cancel an ongoing loading operation when necessary.

![Large map loading progress](screenshots/large-map-loading-progress.png)

### 7. Monitor the Debug Session

The plugin also provides access to the target application's console output during debugging.

![Debug session console](screenshots/debug-session-console.png)

## Installation

**Simple Debugger 2.0.0** can be installed in two ways:

- Through the **Eclipse Marketplace**.
- Through the **P2 Update Site**.

Choose an installation method:

- [Installation from Eclipse Marketplace](#installation-from-eclipse-marketplace)
- [Installation from P2 Update Site](#installation-from-p2-update-site)

### Installation from Eclipse Marketplace

**1. Open Eclipse Marketplace**

In Eclipse, open the **Help** menu and select **Eclipse Marketplace…**.

![Open Eclipse Marketplace](screenshots/open-eclipse-marketplace.png)

**2. Find Simple Debugger**

Enter `Simple Debugger` in the search field and click **Go**.

Find **Simple Debugger 2.0.0** in the search results and click **Install**.

![Find Simple Debugger](screenshots/find-simple-debugger.png)

**3. Trust the Installation Content**

Eclipse displays a security prompt because the installation content is unsigned.

Confirm the installation by clicking **Trust Selected**.

![Trust Unsigned Content](screenshots/trust-unsigned-content-mp.png)

**4. Restart Eclipse**

Once the installation is complete, Eclipse prompts you to restart the IDE.

Click **Restart Now** to apply the changes.

![Restart Eclipse](screenshots/restart-eclipse-mp.png)

### Installation from P2 Update Site

**1. Open the Installation Wizard**

In Eclipse, open the **Help** menu and select **Install New Software…**.

![Open the Installation Wizard](screenshots/open-installation-wizard.png)

**2. Add the Update Site**

In the installation wizard, click **Add…** and enter the following repository details:

- **Name:** `Simple_Debugger_ver.2.0.0`
- **Location:** `https://sergeiaidinov.github.io/simple_debugger_plugin/simple_debugger_plugin_update_site/`

Click **Add** to load the available software.

![Add the Update Site](screenshots/add-update-site.png)

**3. Select Simple Debugger**

Select **Simple Debugger** from the list of available software and click **Next** to proceed with the installation.

![Select Simple Debugger](screenshots/select-plugin.png)

**4. Trust the Installation Content**

Eclipse displays a security prompt because the installation content is unsigned.

Confirm the installation by clicking **Trust Selected**.

![Trust Unsigned Content](screenshots/trust-unsigned-content.png)

**5. Restart Eclipse**

Once the installation is complete, Eclipse prompts you to restart the IDE.

Click **Restart Now** to apply the changes.

![Restart Eclipse](screenshots/restart-eclipse.png)

## Future Development

Further development of **Simple Debugger** will focus on adding more advanced debugging capabilities. Planned features include:

- Ability to invoke methods directly from the debugger.
- Support for specifying command-line arguments (`args[]`) when launching target applications.

## Contributing

Contributions to **Simple Debugger** are welcome! If you have ideas for improvements, bug fixes, or new features, feel free to open an issue or submit a pull request.

For questions, suggestions, or collaboration opportunities, you can contact the author:

**Sergei Aidinov** — [sergey.aydinov@gmail.com](mailto:sergey.aydinov@gmail.com) · [LinkedIn](https://www.linkedin.com/in/sergei-aidinov/)

## Documentation

The JavaDoc documentation for version 2.0.0 will be available after publication:

[Simple Debugger 2.0.0 API Documentation](https://sergeiaidinov.github.io/simple_debugger_plugin/docs/2.0.0/)

## License

This project is licensed under the [MIT License](LICENSE).