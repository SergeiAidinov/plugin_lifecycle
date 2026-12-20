# Target Debug — Demonstration Application

## Overview

**Target Debug** is a Java demonstration application designed to serve as a target program for debugging with [Simple Debugger Plugin](https://github.com/SergeiAidinov/simple_debugger_plugin).

The application provides a deliberately diverse and interconnected object graph for exploring Java objects, inspecting collections, navigating nested structures, and testing different object representation scenarios.

It features a travel-agency-inspired data model, randomly generated tourist records, relationships between objects, and specially constructed test collections.

The application is intended for debugging and inspection purposes rather than as a production business system.

## Application Structure

The application consists of the following classes and interface:

- **Main** — Application entry point. Creates a TargetImpl instance and invokes work().
- **Target** — Defines the application contract through the work() method.
- **TargetImpl** — Implements the demonstration scenario and holds the objects and collections used for inspection.
- **TestDataProvider** — Generates tourist records, relationships, and travel preferences.
- **Tourist** — Represents a tourist with personal information, friends, and attraction preferences.
- **Person** — Represents a person with personal fields and a reference to another Person object.

## Generated Test Data

### Tourists

`TestDataProvider` generates tourist records using predefined collections of first names and surnames.

The application combines 128 first names with 128 surnames, producing **16,384 Tourist instances**.

Each tourist contains:

- A first name.
- A surname.
- A list of friends.
- A map describing travel preferences.

The generated tourists are shuffled and assigned sequential integer identifiers in a map.

### Friends and Relationships

Tourists are randomly divided into groups containing between 2 and 6 members.

Each tourist receives a list of the other members of their group as friends.

This creates an interconnected object graph with multiple references between `Tourist` instances.

The application also creates two `Person` objects:

- Sergei Aidinov
- Ethan Caldwell

Their `friend` fields reference each other, providing a simple example of circular object references.

### Travel Preferences

The application contains a predefined collection of attractions in the following countries:

- France
- Italy
- Germany
- Spain
- Greece
- Japan
- Egypt

For each tourist, the attractions are randomly distributed among three categories:

- `Visited attractions`
- `Wants to visit`
- `Does not want to visit`

The complete list of attractions by country is also included in each tourist's data.

The generated preferences and relationships may differ between application runs.

## Inspection Scenarios

`TargetImpl` deliberately contains different kinds of Java objects and data structures to provide a variety of debugging scenarios.

### Objects and References

- Multiple instances of the same class.
- Objects referencing one another.
- Repeated references to the same objects through different fields and collections.
- Nested objects inside maps, lists, and sets.
- Circular object references.

### Collections

- Maps (`Map`).
- Lists (`List`).
- Sets (`Set`).
- Empty collections.
- Collections containing `null` elements.
- Maps containing `null` keys and values.
- Large collections containing tens of thousands of elements.

### Arrays and Primitive Values

The application includes primitive arrays, integer fields, strings, and other primitive and reference-type values.

### Null Handling

Specially initialized collections contain `null` keys, values, and elements.

These structures are intended to test how the debugger represents null values during object inspection.

## Running the Application

Run the `Main` class to start the target application.

The application creates a `TargetImpl` instance and invokes its `work()` method.

The `work()` method prints information about the objects and their relationships, then enters a long-running loop that repeatedly prints output and sleeps between iterations.

This provides an opportunity to attach a debugger and inspect the application while it is running.

## Purpose

Target Debug serves as a practical demonstration and testing environment for Simple Debugger Plugin.

Its object graph and test data make it possible to examine:

- Object fields and nested references.
- Maps, lists, and sets.
- Collection contents and pagination.
- Null keys, values, and elements.
- Empty collections.
- Primitive arrays.
- Circular and repeated object references.
- Complex nested data structures.

The application is intentionally designed to cover a broad range of object inspection scenarios without introducing unnecessary business logic.